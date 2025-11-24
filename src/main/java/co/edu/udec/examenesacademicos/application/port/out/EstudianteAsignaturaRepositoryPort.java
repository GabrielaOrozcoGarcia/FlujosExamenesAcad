package co.edu.udec.examenesacademicos.application.port.out;

import co.edu.udec.examenesacademicos.domain.model.EstudianteAsignatura;
import java.util.List;

public interface EstudianteAsignaturaRepositoryPort {
    List<EstudianteAsignatura> findByAsignaturaId(Long asignaturaId);
}