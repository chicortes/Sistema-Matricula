package br.edu.pucminas.matriculas.dto;

import br.edu.pucminas.matriculas.model.Papel;
import br.edu.pucminas.matriculas.model.TipoMatricula;
import br.edu.pucminas.matriculas.model.Usuario;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

/** Objetos de entrada e saída da API. Nunca expõem o hash da senha. */
public final class Dtos {

    /** Semestre no formato AAAA-1 ou AAAA-2, por exemplo 2027-1. */
    public static final String SEMESTRE_REGEX = "\\d{4}-[12]";

    private Dtos() {
    }

    public record UsuarioResponse(String id, String nome, String login, Papel papel) {
        public static UsuarioResponse de(Usuario usuario) {
            return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getLogin(), usuario.papel());
        }
    }

    public record MatriculaRequest(@NotBlank String disciplinaId, @NotNull TipoMatricula tipo) {
    }

    public record CursoRequest(@NotBlank String nome, @Min(1) int creditos) {
    }

    public record DisciplinaRequest(
            @NotBlank String codigo,
            @NotBlank String nome,
            @NotBlank String cursoId,
            @NotBlank String professorId,
            @NotBlank @Pattern(regexp = SEMESTRE_REGEX) String semestre) {
    }

    public record UsuarioRequest(
            @NotBlank String nome,
            @NotBlank String login,
            @NotBlank String senha,
            @NotNull Papel papel,
            String matricula,
            String cursoId,
            String departamento) {
    }

    public record PeriodoRequest(
            @NotBlank @Pattern(regexp = SEMESTRE_REGEX) String semestre,
            @NotNull LocalDate inicio,
            @NotNull LocalDate fim) {
    }
}
