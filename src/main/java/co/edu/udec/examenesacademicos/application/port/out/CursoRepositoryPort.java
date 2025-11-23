package co.edu.udec.examenesacademicos.application.port.out;

import co.edu.udec.examenesacademicos.domain.model.Curso;
import java.util.List;
import java.util.Optional;

public interface CursoRepositoryPort {
    Curso save(Curso curso);
    Optional<Curso> findById(Long id);
    List<Curso> findAll();
    List<Curso> findByAnioAcademicoAndSemestre(String anioAcademico, String semestre);
    void deleteById(Long id);
    boolean existsById(Long id);
}