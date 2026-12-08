package br.edu.pucminas.matriculas.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.edu.pucminas.matriculas.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

class PoliticaSenhaTest {

    @Test
    void aceitaSenhaComLetrasENumeros() {
        assertDoesNotThrow(() -> PoliticaSenha.validar("senha1234"));
    }

    @Test
    void recusaSenhaCurta() {
        assertThrows(RegraNegocioException.class, () -> PoliticaSenha.validar("abc1"));
    }

    @Test
    void recusaSenhaSemNumero() {
        assertThrows(RegraNegocioException.class, () -> PoliticaSenha.validar("somenteletras"));
    }

    @Test
    void recusaSenhaSemLetra() {
        assertThrows(RegraNegocioException.class, () -> PoliticaSenha.validar("12345678"));
    }
}
