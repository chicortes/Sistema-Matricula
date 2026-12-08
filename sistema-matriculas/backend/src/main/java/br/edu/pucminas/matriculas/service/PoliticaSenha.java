package br.edu.pucminas.matriculas.service;

import br.edu.pucminas.matriculas.exception.RegraNegocioException;

/** Validação de senha no cadastro: mínimo de 8 caracteres, com pelo menos uma letra e um número. */
public final class PoliticaSenha {

    public static final int TAMANHO_MINIMO = 8;

    private PoliticaSenha() {
    }

    public static void validar(String senha) {
        if (senha == null || senha.length() < TAMANHO_MINIMO) {
            throw new RegraNegocioException("A senha deve ter pelo menos " + TAMANHO_MINIMO + " caracteres");
        }
        if (!senha.matches(".*[A-Za-z].*") || !senha.matches(".*\\d.*")) {
            throw new RegraNegocioException("A senha deve conter letras e números");
        }
    }
}
