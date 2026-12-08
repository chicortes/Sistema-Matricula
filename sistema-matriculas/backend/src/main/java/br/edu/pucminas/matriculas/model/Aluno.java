package br.edu.pucminas.matriculas.model;

public class Aluno extends Usuario {

    private String matricula;
    private String cursoId;

    @Override
    public Papel papel() {
        return Papel.ALUNO;
    }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }
}
