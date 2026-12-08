package br.edu.pucminas.matriculas.controller;

import br.edu.pucminas.matriculas.dto.Dtos.UsuarioResponse;
import br.edu.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.edu.pucminas.matriculas.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarios;

    public AuthController(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    /** Valida as credenciais enviadas (HTTP Basic) e devolve o usuário logado. */
    @GetMapping("/me")
    public UsuarioResponse me(Authentication authentication) {
        return usuarios.findByLogin(authentication.getName())
                .map(UsuarioResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário"));
    }
}
