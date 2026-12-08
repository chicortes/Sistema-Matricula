package br.edu.pucminas.matriculas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.pucminas.matriculas.exception.RegraNegocioException;
import br.edu.pucminas.matriculas.integracao.CobrancaGateway;
import br.edu.pucminas.matriculas.model.Aluno;
import br.edu.pucminas.matriculas.model.Disciplina;
import br.edu.pucminas.matriculas.model.Matricula;
import br.edu.pucminas.matriculas.model.PeriodoMatricula;
import br.edu.pucminas.matriculas.model.StatusDisciplina;
import br.edu.pucminas.matriculas.model.StatusMatricula;
import br.edu.pucminas.matriculas.model.TipoMatricula;
import br.edu.pucminas.matriculas.repository.DisciplinaRepository;
import br.edu.pucminas.matriculas.repository.MatriculaRepository;
import br.edu.pucminas.matriculas.repository.PeriodoMatriculaRepository;
import br.edu.pucminas.matriculas.repository.UsuarioRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MatriculaServiceTest {

    /** Hoje é 10/02/2027, dentro do período de 01/02 a 28/02. */
    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2027-02-10T12:00:00Z"), ZoneId.of("America/Sao_Paulo"));

    @Mock DisciplinaRepository disciplinas;
    @Mock MatriculaRepository matriculas;
    @Mock PeriodoMatriculaRepository periodos;
    @Mock UsuarioRepository usuarios;
    @Mock CobrancaGateway cobranca;

    private MatriculaService service;
    private Disciplina disciplina;
    private PeriodoMatricula periodo;

    @BeforeEach
    void setUp() {
        service = new MatriculaService(disciplinas, matriculas, periodos, usuarios, cobranca, CLOCK);

        Aluno aluno = new Aluno();
        aluno.setId("a1");
        aluno.setLogin("ana");
        when(usuarios.findByLogin("ana")).thenReturn(Optional.of(aluno));

        disciplina = new Disciplina();
        disciplina.setId("d1");
        disciplina.setSemestre("2027-1");
        disciplina.setStatus(StatusDisciplina.PREVISTA);
        disciplina.setProfessorId("p1");
        when(disciplinas.findById("d1")).thenReturn(Optional.of(disciplina));

        periodo = new PeriodoMatricula();
        periodo.setSemestre("2027-1");
        periodo.setInicio(LocalDate.of(2027, 2, 1));
        periodo.setFim(LocalDate.of(2027, 2, 28));
        when(periodos.findBySemestre("2027-1")).thenReturn(Optional.of(periodo));

        when(matriculas.save(any(Matricula.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
    }

    @Test
    void aceitaMatriculaObrigatoriaEnviaCobranca() {
        Matricula matricula = service.realizarMatricula("ana", "d1", TipoMatricula.OBRIGATORIA);

        assertEquals(StatusMatricula.ATIVA, matricula.getStatus());
        assertEquals("2027-1", matricula.getSemestre());
        verify(cobranca).notificarMatricula(any(Matricula.class));
    }

    @Test
    void recusaQuintaDisciplinaObrigatoria() { // RN01
        when(matriculas.countByAlunoIdAndSemestreAndTipoAndStatus(
                anyString(), anyString(), eq(TipoMatricula.OBRIGATORIA), eq(StatusMatricula.ATIVA))).thenReturn(4L);

        assertThrows(RegraNegocioException.class,
                () -> service.realizarMatricula("ana", "d1", TipoMatricula.OBRIGATORIA));
    }

    @Test
    void recusaTerceiraDisciplinaOptativa() { // RN01
        when(matriculas.countByAlunoIdAndSemestreAndTipoAndStatus(
                anyString(), anyString(), eq(TipoMatricula.OPTATIVA), eq(StatusMatricula.ATIVA))).thenReturn(2L);

        assertThrows(RegraNegocioException.class,
                () -> service.realizarMatricula("ana", "d1", TipoMatricula.OPTATIVA));
    }

    @Test
    void recusaDisciplinaLotada() { // RN04
        when(matriculas.countByDisciplinaIdAndStatus("d1", StatusMatricula.ATIVA)).thenReturn(60L);

        assertThrows(RegraNegocioException.class,
                () -> service.realizarMatricula("ana", "d1", TipoMatricula.OBRIGATORIA));
    }

    @Test
    void recusaMatriculaForaDoPeriodo() { // RN02
        periodo.setInicio(LocalDate.of(2027, 1, 1));
        periodo.setFim(LocalDate.of(2027, 1, 31));

        assertThrows(RegraNegocioException.class,
                () -> service.realizarMatricula("ana", "d1", TipoMatricula.OBRIGATORIA));
    }

    @Test
    void encerramentoCancelaDisciplinaComMenosDeTresAlunos() { // RN03
        periodo.setInicio(LocalDate.of(2027, 1, 1));
        periodo.setFim(LocalDate.of(2027, 1, 31));
        when(disciplinas.findBySemestre("2027-1")).thenReturn(List.of(disciplina));
        when(matriculas.countByDisciplinaIdAndStatus("d1", StatusMatricula.ATIVA)).thenReturn(2L);

        service.encerrarPeriodo("2027-1");

        assertEquals(StatusDisciplina.CANCELADA, disciplina.getStatus());
    }

    @Test
    void encerramentoMantemDisciplinaComTresAlunos() { // RN03
        periodo.setInicio(LocalDate.of(2027, 1, 1));
        periodo.setFim(LocalDate.of(2027, 1, 31));
        when(disciplinas.findBySemestre("2027-1")).thenReturn(List.of(disciplina));
        when(matriculas.countByDisciplinaIdAndStatus("d1", StatusMatricula.ATIVA)).thenReturn(3L);

        service.encerrarPeriodo("2027-1");

        assertEquals(StatusDisciplina.ATIVA, disciplina.getStatus());
    }

    @Test
    void encerramentoNaoAcontecePeloMeioDoPeriodo() { // RN03: só depois do fim do período
        assertThrows(RegraNegocioException.class, () -> service.encerrarPeriodo("2027-1"));
    }
}
