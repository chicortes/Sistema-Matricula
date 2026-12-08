package br.edu.pucminas.matriculas.model;

public class Secretaria extends Usuario {

    @Override
    public Papel papel() {
        return Papel.SECRETARIA;
    }
}
