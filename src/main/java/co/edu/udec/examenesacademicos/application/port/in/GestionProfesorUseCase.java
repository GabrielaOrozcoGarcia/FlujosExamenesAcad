package co.edu.udec.examenesacademicos.application.port.in;

import co.edu.udec.examenesacademicos.domain.model.Profesor;
import java.util.List;
import java.util.Optional;

public interface GestionProfesorUseCase {
    Profesor crearProfesor(Profesor profesor);
    Optional<Profesor> obtenerProfesorPorId(Long id);
    List<Profesor> obtenerTodosLosProfesores();
    Profesor actualizarProfesor(Long id, Profesor profesor);
    void eliminarProfesor(Long id);
}