package br.edu.pucminas.matriculas.controller;

import br.edu.pucminas.matriculas.dto.Dtos.UsuarioResponse;
import br.edu.pucminas.matriculas.model.Curso;
import br.edu.pucminas.matriculas.model.Disciplina;
import br.edu.pucminas.matriculas.repository.CursoRepository;
import br.edu.pucminas.matriculas.repository.DisciplinaRepository;
import br.edu.pucminas.matriculas.service.MatriculaService;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Consultas de cursos e disciplinas, disponíveis para qualquer usuário autenticado. */
@RestController
public class CatalogoController {

    private final CursoRepository cursos;
    private final DisciplinaRepository disciplinas;
    private final MatriculaService matriculaService;

    public CatalogoController(CursoRepository cursos, DisciplinaRepository disciplinas,
                              MatriculaService matriculaService) {
        this.cursos = cursos;
        this.disciplinas = disciplinas;
        this.matriculaService = matriculaService;
    }

    @GetMapping("/api/cursos")
    public List<Curso> listarCursos() {
        return cursos.findAll();
    }

    @GetMapping("/api/disciplinas")
    public List<Disciplina> listarDisciplinas(@RequestParam String semestre) {
        return disciplinas.findBySemestre(semestre);
    }

    /** Alunos matriculados em uma disciplina (professor da disciplina ou secretaria). */
    @GetMapping("/api/disciplinas/{id}/alunos")
    public List<UsuarioResponse> alunosDaDisciplina(@PathVariable String id, Authentication authentication) {
        return matriculaService.alunosMatriculados(authentication.getName(), id).stream()
                .map(UsuarioResponse::de)
                .toList();
    }
}
