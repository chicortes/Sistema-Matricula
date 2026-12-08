package br.edu.pucminas.matriculas.exception;

/** Violação de uma regra de negócio (RN01 a RN06, período fechado, senha fraca etc.). Resposta HTTP 422. */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
