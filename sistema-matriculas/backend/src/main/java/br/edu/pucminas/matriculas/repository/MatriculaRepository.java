package br.edu.pucminas.matriculas.repository;

import br.edu.pucminas.matriculas.model.Matricula;
import br.edu.pucminas.matriculas.model.StatusMatricula;
import br.edu.pucminas.matriculas.model.TipoMatricula;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {

    List<Matricula> findByAlunoIdAndSemestre(String alunoId, String semestre);

    List<Matricula> findByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);

    boolean existsByAlunoIdAndDisciplinaIdAndStatus(String alunoId, String disciplinaId, StatusMatricula status);

    long countByAlunoIdAndSemestreAndTipoAndStatus(String alunoId, String semestre, TipoMatricula tipo,
                                                   StatusMatricula status);

    long countByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);
}
