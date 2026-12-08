package br.edu.pucminas.matriculas.repository;

import br.edu.pucminas.matriculas.model.PeriodoMatricula;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PeriodoMatriculaRepository extends MongoRepository<PeriodoMatricula, String> {

    Optional<PeriodoMatricula> findBySemestre(String semestre);
}
