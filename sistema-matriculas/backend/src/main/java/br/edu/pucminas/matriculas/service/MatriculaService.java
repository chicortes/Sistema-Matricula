package br.edu.pucminas.matriculas.service;

import br.edu.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.edu.pucminas.matriculas.exception.RegraNegocioException;
import br.edu.pucminas.matriculas.integracao.CobrancaGateway;
import br.edu.pucminas.matriculas.model.Disciplina;
import br.edu.pucminas.matriculas.model.Matricula;
import br.edu.pucminas.matriculas.model.PeriodoMatricula;
import br.edu.pucminas.matriculas.model.Professor;
import br.edu.pucminas.matriculas.model.StatusDisciplina;
import br.edu.pucminas.matriculas.model.StatusMatricula;
import br.edu.pucminas.matriculas.model.TipoMatricula;
import br.edu.pucminas.matriculas.model.Usuario;
import br.edu.pucminas.matriculas.repository.DisciplinaRepository;
import br.edu.pucminas.matriculas.repository.MatriculaRepository;
import br.edu.pucminas.matriculas.repository.PeriodoMatriculaRepository;
import br.edu.pucminas.matriculas.repository.UsuarioRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

/** Regras de matrícula (RN01 a RN05). */
@Service
public class MatriculaService {

    public static final int MAX_OBRIGATORIAS = 4;  // RN01
    public static final int MAX_OPTATIVAS = 2;     // RN01
    public static final int LIMITE_ALUNOS = 60;    // RN04
    public static final int MINIMO_ALUNOS = 3;     // RN03

    private final DisciplinaRepository disciplinas;
    private final MatriculaRepository matriculas;
    private final PeriodoMatriculaRepository periodos;
    private final UsuarioRepository usuarios;
    private final CobrancaGateway cobranca;
    private final Clock clock;

    public MatriculaService(DisciplinaRepository disciplinas, MatriculaRepository matriculas,
                            PeriodoMatriculaRepository periodos, UsuarioRepository usuarios,
                            CobrancaGateway cobranca, Clock clock) {
        this.disciplinas = disciplinas;
        this.matriculas = matriculas;
        this.periodos = periodos;
        this.usuarios = usuarios;
        this.cobranca = cobranca;
        this.clock = clock;
    }

    /**
     * Matricula o aluno (identificado pelo login) em uma disciplina do semestre.
     * Valida: disciplina aberta, período de matrícula aberto (RN02), duplicidade,
     * limite por tipo (RN01) e lotação de 60 alunos (RN04). Depois notifica a cobrança (RN05).
     */
    public Matricula realizarMatricula(String login, String disciplinaId, TipoMatricula tipo) {
        String alunoId = idDoUsuario(login);
        Disciplina disciplina = buscarDisciplina(disciplinaId);
        if (disciplina.getStatus() != StatusDisciplina.PREVISTA) {
            throw new RegraNegocioException("Disciplina não está disponível para matrícula");
        }
        exigirPeriodoAberto(disciplina.getSemestre());

        if (matriculas.existsByAlunoIdAndDisciplinaIdAndStatus(alunoId, disciplinaId, StatusMatricula.ATIVA)) {
            throw new RegraNegocioException("Aluno já está matriculado nesta disciplina");
        }

        int limite = tipo == TipoMatricula.OBRIGATORIA ? MAX_OBRIGATORIAS : MAX_OPTATIVAS;
        long jaMatriculadoNoTipo = matriculas.countByAlunoIdAndSemestreAndTipoAndStatus(
                alunoId, disciplina.getSemestre(), tipo, StatusMatricula.ATIVA);
        if (jaMatriculadoNoTipo >= limite) {
            String nomeTipo = tipo == TipoMatricula.OBRIGATORIA ? "obrigatórias" : "optativas";
            throw new RegraNegocioException("Limite de " + limite + " disciplinas " + nomeTipo + " no semestre atingido");
        }

        if (matriculas.countByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.ATIVA) >= LIMITE_ALUNOS) {
            throw new RegraNegocioException("Disciplina lotada: limite de " + LIMITE_ALUNOS + " alunos atingido");
        }

        Matricula matricula = new Matricula();
        matricula.setAlunoId(alunoId);
        matricula.setDisciplinaId(disciplinaId);
        matricula.setSemestre(disciplina.getSemestre());
        matricula.setTipo(tipo);
        matricula.setStatus(StatusMatricula.ATIVA);
        matricula.setDataHora(Instant.now(clock));

        Matricula salva = matriculas.save(matricula);
        cobranca.notificarMatricula(salva);
        return salva;
    }

    /** Cancela uma matrícula própria, somente com o período de matrícula aberto (RN02). */
    public void cancelarMatricula(String login, String matriculaId) {
        String alunoId = idDoUsuario(login);
        Matricula matricula = matriculas.findById(matriculaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula"));
        if (!matricula.getAlunoId().equals(alunoId)) {
            throw new AccessDeniedException("Esta matrícula pertence a outro aluno");
        }
        if (matricula.getStatus() != StatusMatricula.ATIVA) {
            throw new RegraNegocioException("Matrícula já está cancelada");
        }
        exigirPeriodoAberto(matricula.getSemestre());
        matricula.setStatus(StatusMatricula.CANCELADA);
        matriculas.save(matricula);
    }

    /** Matrículas do aluno logado no semestre. */
    public List<Matricula> listarMinhasMatriculas(String login, String semestre) {
        return matriculas.findByAlunoIdAndSemestre(idDoUsuario(login), semestre);
    }

    /**
     * Alunos matriculados em uma disciplina. Professor só consulta as próprias disciplinas;
     * secretaria consulta qualquer uma.
     */
    public List<Usuario> alunosMatriculados(String login, String disciplinaId) {
        Usuario solicitante = usuarioPorLogin(login);
        Disciplina disciplina = buscarDisciplina(disciplinaId);
        if (solicitante instanceof Professor && !solicitante.getId().equals(disciplina.getProfessorId())) {
            throw new AccessDeniedException("Esta disciplina não é ministrada por você");
        }
        List<String> alunoIds = matriculas.findByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.ATIVA)
                .stream()
                .map(Matricula::getAlunoId)
                .toList();
        return usuarios.findAllById(alunoIds).stream().toList();
    }

    /**
     * Encerra o período de matrícula de um semestre (RN03): cada disciplina PREVISTA com
     * pelo menos 3 alunos fica ATIVA; as demais são CANCELADAS, junto com suas matrículas.
     * Só pode ser executado depois do fim do período.
     */
    public void encerrarPeriodo(String semestre) {
        PeriodoMatricula periodo = periodos.findBySemestre(semestre)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Período de matrícula de " + semestre));
        if (!periodo.jaEncerrado(LocalDate.now(clock))) {
            throw new RegraNegocioException("O período de matrícula ainda não terminou");
        }
        for (Disciplina disciplina : disciplinas.findBySemestre(semestre)) {
            if (disciplina.getStatus() != StatusDisciplina.PREVISTA) {
                continue;
            }
            long inscritos = matriculas.countByDisciplinaIdAndStatus(disciplina.getId(), StatusMatricula.ATIVA);
            if (inscritos >= MINIMO_ALUNOS) {
                disciplina.setStatus(StatusDisciplina.ATIVA);
            } else {
                disciplina.setStatus(StatusDisciplina.CANCELADA);
                for (Matricula matricula : matriculas.findByDisciplinaIdAndStatus(disciplina.getId(), StatusMatricula.ATIVA)) {
                    matricula.setStatus(StatusMatricula.CANCELADA);
                    matriculas.save(matricula);
                }
            }
            disciplinas.save(disciplina);
        }
    }

    private void exigirPeriodoAberto(String semestre) {
        PeriodoMatricula periodo = periodos.findBySemestre(semestre)
                .orElseThrow(() -> new RegraNegocioException("Não há período de matrícula definido para " + semestre));
        if (!periodo.estaAberto(LocalDate.now(clock))) {
            throw new RegraNegocioException("O período de matrícula de " + semestre + " não está aberto");
        }
    }

    private Disciplina buscarDisciplina(String disciplinaId) {
        return disciplinas.findById(disciplinaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina"));
    }

    private Usuario usuarioPorLogin(String login) {
        return usuarios.findByLogin(login)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário"));
    }

    private String idDoUsuario(String login) {
        return usuarioPorLogin(login).getId();
    }
}
