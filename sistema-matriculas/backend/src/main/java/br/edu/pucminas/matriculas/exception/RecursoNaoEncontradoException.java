package br.edu.pucminas.matriculas.exception;

/** Recurso referenciado não existe. Resposta HTTP 404. */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String recurso) {
        super(recurso + " não encontrado");
    }
}
