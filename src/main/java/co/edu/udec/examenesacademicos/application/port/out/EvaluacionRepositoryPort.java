package co.edu.udec.examenesacademicos.application.port.out;

import co.edu.udec.examenesacademicos.domain.model.Evaluacion;
import java.util.List;
import java.util.Optional;

public interface EvaluacionRepositoryPort {
    List<Evaluacion> findByAsignaturaId(Long asignaturaId);
    Optional<Evaluacion> findById(Long id);
}