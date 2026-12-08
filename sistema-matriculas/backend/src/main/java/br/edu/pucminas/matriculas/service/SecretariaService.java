package br.edu.pucminas.matriculas.service;

import br.edu.pucminas.matriculas.dto.Dtos.CursoRequest;
import br.edu.pucminas.matriculas.dto.Dtos.DisciplinaRequest;
import br.edu.pucminas.matriculas.dto.Dtos.UsuarioRequest;
import br.edu.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.edu.pucminas.matriculas.exception.RegraNegocioException;
import br.edu.pucminas.matriculas.model.Aluno;
import br.edu.pucminas.matriculas.model.Curriculo;
import br.edu.pucminas.matriculas.model.Curso;
import br.edu.pucminas.matriculas.model.Disciplina;
import br.edu.pucminas.matriculas.model.PeriodoMatricula;
import br.edu.pucminas.matriculas.model.Professor;
import br.edu.pucminas.matriculas.model.Secretaria;
import br.edu.pucminas.matriculas.model.StatusDisciplina;
import br.edu.pucminas.matriculas.model.Usuario;
import br.edu.pucminas.matriculas.repository.CurriculoRepository;
import br.edu.pucminas.matriculas.repository.CursoRepository;
import br.edu.pucminas.matriculas.repository.DisciplinaRepository;
import br.edu.pucminas.matriculas.repository.PeriodoMatriculaRepository;
import br.edu.pucminas.matriculas.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Cadastros e configuração feitos pela secretaria. */
@Service
public class SecretariaService {

    private final CursoRepository cursos;
    private final DisciplinaRepository disciplinas;
    private final UsuarioRepository usuarios;
    private final CurriculoRepository curriculos;
    private final PeriodoMatriculaRepository periodos;
    private final PasswordEncoder encoder;

    public SecretariaService(CursoRepository cursos, DisciplinaRepository disciplinas, UsuarioRepository usuarios,
                             CurriculoRepository curriculos, PeriodoMatriculaRepository periodos,
                             PasswordEncoder encoder) {
        this.cursos = cursos;
        this.disciplinas = disciplinas;
        this.usuarios = usuarios;
        this.curriculos = curriculos;
        this.periodos = periodos;
        this.encoder = encoder;
    }

    public Curso cadastrarCurso(CursoRequest request) {
        Curso curso = new Curso();
        curso.setNome(request.nome());
        curso.setCreditos(request.creditos());
        return cursos.save(curso);
    }

    /** Cria a disciplina no estado PREVISTA, vinculada a um curso e a um professor existentes. */
    public Disciplina cadastrarDisciplina(DisciplinaRequest request) {
        if (!cursos.existsById(request.cursoId())) {
            throw new RecursoNaoEncontradoException("Curso");
        }
        Usuario professor = usuarios.findById(request.professorId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor"));
        if (!(professor instanceof Professor)) {
            throw new RegraNegocioException("O responsável pela disciplina precisa ser um professor");
        }
        Disciplina disciplina = new Disciplina();
        disciplina.setCodigo(request.codigo());
        disciplina.setNome(request.nome());
        disciplina.setCursoId(request.cursoId());
        disciplina.setProfessorId(request.professorId());
        disciplina.setSemestre(request.semestre());
        disciplina.setStatus(StatusDisciplina.PREVISTA);
        return disciplinas.save(disciplina);
    }

    /** Cadastra aluno, professor ou secretaria. A senha é validada pela política e guardada com BCrypt. */
    public Usuario cadastrarUsuario(UsuarioRequest request) {
        if (usuarios.existsByLogin(request.login())) {
            throw new RegraNegocioException("Já existe usuário com o login '" + request.login() + "'");
        }
        PoliticaSenha.validar(request.senha());

        Usuario usuario = switch (request.papel()) {
            case ALUNO -> {
                Aluno aluno = new Aluno();
                aluno.setMatricula(request.matricula());
                aluno.setCursoId(request.cursoId());
                yield aluno;
            }
            case PROFESSOR -> {
                Professor professor = new Professor();
                professor.setDepartamento(request.departamento());
                yield professor;
            }
            case SECRETARIA -> new Secretaria();
        };
        usuario.setNome(request.nome());
        usuario.setLogin(request.login());
        usuario.setSenhaHash(encoder.encode(request.senha()));
        return usuarios.save(usuario);
    }

    public List<Usuario> listarProfessores() {
        return usuarios.findAll().stream().filter(u -> u instanceof Professor).toList();
    }

    /** Publica (ou atualiza) o currículo do semestre com todas as disciplinas cadastradas nele. */
    public Curriculo gerarCurriculo(String semestre) {
        List<String> ids = new ArrayList<>();
        for (Disciplina disciplina : disciplinas.findBySemestre(semestre)) {
            ids.add(disciplina.getId());
        }
        Curriculo curriculo = curriculos.findBySemestre(semestre).orElseGet(Curriculo::new);
        curriculo.setSemestre(semestre);
        curriculo.setDisciplinaIds(ids);
        return curriculos.save(curriculo);
    }

    public PeriodoMatricula abrirPeriodo(String semestre, LocalDate inicio, LocalDate fim) {
        if (fim.isBefore(inicio)) {
            throw new RegraNegocioException("A data final do período não pode ser anterior à inicial");
        }
        if (periodos.findBySemestre(semestre).isPresent()) {
            throw new RegraNegocioException("Já existe período de matrícula para " + semestre);
        }
        PeriodoMatricula periodo = new PeriodoMatricula();
        periodo.setSemestre(semestre);
        periodo.setInicio(inicio);
        periodo.setFim(fim);
        return periodos.save(periodo);
    }
}
