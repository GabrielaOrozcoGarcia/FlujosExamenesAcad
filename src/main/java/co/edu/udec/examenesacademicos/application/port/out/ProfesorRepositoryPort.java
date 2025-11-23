package co.edu.udec.examenesacademicos.application.port.out;

import co.edu.udec.examenesacademicos.domain.model.Profesor;
import java.util.List;
import java.util.Optional;

public interface ProfesorRepositoryPort {
    Profesor save(Profesor profesor);
    Optional<Profesor> findById(Long id);
    List<Profesor> findAll();
    void deleteById(Long id);
    boolean existsById(Long id);
    void asignarProfesor(Long idAsignatura, Long idProfesor);
}