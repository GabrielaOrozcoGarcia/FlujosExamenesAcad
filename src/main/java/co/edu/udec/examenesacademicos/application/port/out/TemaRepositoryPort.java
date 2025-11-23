package co.edu.udec.examenesacademicos.application.port.out;

import co.edu.udec.examenesacademicos.domain.model.Tema;
import java.util.List;
import java.util.Optional;

public interface TemaRepositoryPort {
    Tema save(Tema tema);
    Optional<Tema> findById(Long id);
    List<Tema> findByAsignaturaId(Long idAsignatura);
    List<Tema> findAll();
    void deleteById(Long id);
    boolean existsById(Long id);
}