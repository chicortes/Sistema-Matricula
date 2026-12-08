package br.edu.pucminas.matriculas.model;

public class Professor extends Usuario {

    private String departamento;

    @Override
    public Papel papel() {
        return Papel.PROFESSOR;
    }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
}
