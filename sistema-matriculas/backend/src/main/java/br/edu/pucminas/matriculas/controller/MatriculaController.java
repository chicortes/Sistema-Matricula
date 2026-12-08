package br.edu.pucminas.matriculas.controller;

import br.edu.pucminas.matriculas.dto.Dtos.MatriculaRequest;
import br.edu.pucminas.matriculas.model.Matricula;
import br.edu.pucminas.matriculas.service.MatriculaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Matrículas do aluno logado (apenas papel ALUNO, ver SecurityConfig). */
@RestController
@RequestMapping("/api/matriculas")
public class MatriculaController {

    private final MatriculaService service;

    public MatriculaController(MatriculaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Matricula matricular(@Valid @RequestBody MatriculaRequest request, Authentication authentication) {
        return service.realizarMatricula(authentication.getName(), request.disciplinaId(), request.tipo());
    }

    @GetMapping
    public List<Matricula> minhas(@RequestParam String semestre, Authentication authentication) {
        return service.listarMinhasMatriculas(authentication.getName(), semestre);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@PathVariable String id, Authentication authentication) {
        service.cancelarMatricula(authentication.getName(), id);
    }
}
