package br.edu.pucminas.matriculas.controller;

import br.edu.pucminas.matriculas.dto.Dtos.CursoRequest;
import br.edu.pucminas.matriculas.dto.Dtos.DisciplinaRequest;
import br.edu.pucminas.matriculas.dto.Dtos.PeriodoRequest;
import br.edu.pucminas.matriculas.dto.Dtos.UsuarioRequest;
import br.edu.pucminas.matriculas.dto.Dtos.UsuarioResponse;
import br.edu.pucminas.matriculas.model.Curriculo;
import br.edu.pucminas.matriculas.model.Curso;
import br.edu.pucminas.matriculas.model.Disciplina;
import br.edu.pucminas.matriculas.model.PeriodoMatricula;
import br.edu.pucminas.matriculas.service.MatriculaService;
import br.edu.pucminas.matriculas.service.SecretariaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Operações da secretaria (apenas papel SECRETARIA, ver SecurityConfig). */
@RestController
@RequestMapping("/api/secretaria")
public class SecretariaController {

    private final SecretariaService secretaria;
    private final MatriculaService matriculas;

    public SecretariaController(SecretariaService secretaria, MatriculaService matriculas) {
        this.secretaria = secretaria;
        this.matriculas = matriculas;
    }

    @PostMapping("/cursos")
    @ResponseStatus(HttpStatus.CREATED)
    public Curso cadastrarCurso(@Valid @RequestBody CursoRequest request) {
        return secretaria.cadastrarCurso(request);
    }

    @PostMapping("/disciplinas")
    @ResponseStatus(HttpStatus.CREATED)
    public Disciplina cadastrarDisciplina(@Valid @RequestBody DisciplinaRequest request) {
        return secretaria.cadastrarDisciplina(request);
    }

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse cadastrarUsuario(@Valid @RequestBody UsuarioRequest request) {
        return UsuarioResponse.de(secretaria.cadastrarUsuario(request));
    }

    @GetMapping("/professores")
    public List<UsuarioResponse> listarProfessores() {
        return secretaria.listarProfessores().stream().map(UsuarioResponse::de).toList();
    }

    @PostMapping("/curriculos/{semestre}")
    public Curriculo gerarCurriculo(@PathVariable String semestre) {
        return secretaria.gerarCurriculo(semestre);
    }

    @PostMapping("/periodos")
    @ResponseStatus(HttpStatus.CREATED)
    public PeriodoMatricula abrirPeriodo(@Valid @RequestBody PeriodoRequest request) {
        return secretaria.abrirPeriodo(request.semestre(), request.inicio(), request.fim());
    }

    @PostMapping("/periodos/{semestre}/encerramento")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void encerrarPeriodo(@PathVariable String semestre) {
        matriculas.encerrarPeriodo(semestre);
    }
}
