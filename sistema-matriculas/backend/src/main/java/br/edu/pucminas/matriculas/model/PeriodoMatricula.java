package br.edu.pucminas.matriculas.model;

import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Janela de datas (inclusive) em que alunos podem se matricular e cancelar no semestre (RN02). */
@Document("periodos_matricula")
public class PeriodoMatricula {

    @Id
    private String id;
    @Indexed(unique = true)
    private String semestre;
    private LocalDate inicio;
    private LocalDate fim;

    public boolean estaAberto(LocalDate data) {
        return !data.isBefore(inicio) && !data.isAfter(fim);
    }

    public boolean jaEncerrado(LocalDate data) {
        return data.isAfter(fim);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }

    public LocalDate getInicio() { return inicio; }
    public void setInicio(LocalDate inicio) { this.inicio = inicio; }

    public LocalDate getFim() { return fim; }
    public void setFim(LocalDate fim) { this.fim = fim; }
}
