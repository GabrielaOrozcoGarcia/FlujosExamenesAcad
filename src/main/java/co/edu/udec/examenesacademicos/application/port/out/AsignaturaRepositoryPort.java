package co.edu.udec.examenesacademicos.application.port.out;

import co.edu.udec.examenesacademicos.domain.model.Asignatura;
import java.util.List;
import java.util.Optional;

public interface AsignaturaRepositoryPort {
    Asignatura save(Asignatura asignatura);
    Optional<Asignatura> findById(Long id);
    List<Asignatura> findAll();
    void deleteById(Long id);
    boolean existsById(Long id);
}