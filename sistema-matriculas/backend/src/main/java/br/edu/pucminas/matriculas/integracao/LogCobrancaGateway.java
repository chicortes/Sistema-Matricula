package br.edu.pucminas.matriculas.integracao;

import br.edu.pucminas.matriculas.model.Matricula;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Implementação de apoio: apenas registra no log a notificação de cobrança.
 * Substitua por um cliente HTTP quando o Sistema de Cobranças estiver disponível.
 */
@Component
public class LogCobrancaGateway implements CobrancaGateway {

    private static final Logger log = LoggerFactory.getLogger(LogCobrancaGateway.class);

    @Override
    public void notificarMatricula(Matricula matricula) {
        log.info("Cobrança notificada: aluno={} disciplina={} semestre={} tipo={}",
                matricula.getAlunoId(), matricula.getDisciplinaId(), matricula.getSemestre(), matricula.getTipo());
    }
}
