package co.edu.udec.examenesacademicos.application.port.in;

import co.edu.udec.examenesacademicos.domain.model.Asignatura;
import java.util.List;
import java.util.Optional;

public interface GestionAsignaturaUseCase {
    Asignatura crearAsignatura(Asignatura asignatura);
    Optional<Asignatura> obtenerAsignaturaPorId(Long id);
    List<Asignatura> obtenerTodasLasAsignaturas();
    Asignatura actualizarAsignatura(Long id, Asignatura asignatura);
    void eliminarAsignatura(Long id);
    Asignatura asignarProfesor(Long idAsignatura, Long idProfesor);
}