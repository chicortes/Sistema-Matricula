package br.edu.pucminas.matriculas.integracao;

import br.edu.pucminas.matriculas.model.Matricula;

/** Contrato com o Sistema de Cobranças (sistema externo). RN05. */
public interface CobrancaGateway {

    void notificarMatricula(Matricula matricula);
}
