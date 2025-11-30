package co.edu.udec.examenesacademicos.domain.service;

import co.edu.udec.examenesacademicos.application.port.in.GestionAsignaturaUseCase;
import co.edu.udec.examenesacademicos.application.port.out.AsignaturaRepositoryPort;
import co.edu.udec.examenesacademicos.application.port.out.ProfesorRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Asignatura;
import java.util.List;
import java.util.Optional;

public class GestionAsignaturaService implements GestionAsignaturaUseCase {

    private final AsignaturaRepositoryPort asignaturaRepositoryPort;
    private final ProfesorRepositoryPort profesorRepositoryPort;

    public GestionAsignaturaService(AsignaturaRepositoryPort asignaturaRepositoryPort,
                                    ProfesorRepositoryPort profesorRepositoryPort) {
        this.asignaturaRepositoryPort = asignaturaRepositoryPort;
        this.profesorRepositoryPort = profesorRepositoryPort;
    }

    @Override
    public Asignatura crearAsignatura(Asignatura asignatura) {
        // Validaciones de negocio
        if (asignatura.getNombreAsignatura() == null || asignatura.getNombreAsignatura().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la asignatura es requerido");
        }
        if (asignatura.getCreditos() == null || asignatura.getCreditos() <= 0) {
            throw new IllegalArgumentException("Los creditos deben ser mayores a 0");
        }
        if (asignatura.getIdCurso() == null) {
            throw new IllegalArgumentException("El ID del curso es requerido");
        }

        return asignaturaRepositoryPort.save(asignatura);
    }

    @Override
    public Optional<Asignatura> obtenerAsignaturaPorId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de asignatura invalido");
        }
        return asignaturaRepositoryPort.findById(id);
    }

    @Override
    public List<Asignatura> obtenerTodasLasAsignaturas() {
        return asignaturaRepositoryPort.findAll();
    }

    @Override
    public Asignatura actualizarAsignatura(Long id, Asignatura asignatura) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de asignatura invalido");
        }

        // Verificar que la asignatura existe
        Optional<Asignatura> asignaturaExistente = asignaturaRepositoryPort.findById(id);
        if (asignaturaExistente.isEmpty()) {
            throw new IllegalArgumentException("Asignatura no encontrada con ID: " + id);
        }

        // Validaciones de negocio
        if (asignatura.getNombreAsignatura() == null || asignatura.getNombreAsignatura().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la asignatura es requerido");
        }
        if (asignatura.getCreditos() == null || asignatura.getCreditos() <= 0) {
            throw new IllegalArgumentException("Los creditos deben ser mayores a 0");
        }

        // Mantener el ID original
        asignatura.setIdAsignatura(id);
        return asignaturaRepositoryPort.save(asignatura);
    }

    @Override
    public void eliminarAsignatura(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de asignatura invalido");
        }

        // Verificar que la asignatura existe
        if (!asignaturaRepositoryPort.existsById(id)) {
            throw new IllegalArgumentException("Asignatura no encontrada con ID: " + id);
        }

        asignaturaRepositoryPort.deleteById(id);
    }

    @Override
    public Asignatura asignarProfesor(Long idAsignatura, Long idProfesor) {
        if (idAsignatura == null || idAsignatura <= 0) {
            throw new IllegalArgumentException("ID de asignatura invalido");
        }
        if (idProfesor == null || idProfesor <= 0) {
            throw new IllegalArgumentException("ID de profesor invalido");
        }

        // Verificar que la asignatura existe
        Optional<Asignatura> asignaturaOpt = asignaturaRepositoryPort.findById(idAsignatura);
        if (asignaturaOpt.isEmpty()) {
            throw new IllegalArgumentException("Asignatura no encontrada con ID: " + idAsignatura);
        }

        // Verificar que el profesor existe
        Optional<co.edu.udec.examenesacademicos.domain.model.Profesor> profesorOpt =
                profesorRepositoryPort.findById(idProfesor);
        if (profesorOpt.isEmpty()) {
            throw new IllegalArgumentException("Profesor no encontrado con ID: " + idProfesor);
        }

        Asignatura asignatura = asignaturaOpt.get();
        asignatura.setIdProfesor(idProfesor);

        // Actualizar la asignatura con el profesor asignado
        return asignaturaRepositoryPort.save(asignatura);
    }
}