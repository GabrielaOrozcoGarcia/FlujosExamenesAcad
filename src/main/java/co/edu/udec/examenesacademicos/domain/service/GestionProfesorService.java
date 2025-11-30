package co.edu.udec.examenesacademicos.domain.service;

import co.edu.udec.examenesacademicos.application.port.in.GestionProfesorUseCase;
import co.edu.udec.examenesacademicos.application.port.out.ProfesorRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Profesor;
import java.util.List;
import java.util.Optional;

public class GestionProfesorService implements GestionProfesorUseCase {

    private final ProfesorRepositoryPort profesorRepositoryPort;

    public GestionProfesorService(ProfesorRepositoryPort profesorRepositoryPort) {
        this.profesorRepositoryPort = profesorRepositoryPort;
    }

    @Override
    public Profesor crearProfesor(Profesor profesor) {
        // Validaciones de negocio
        if (profesor.getNombres() == null || profesor.getNombres().trim().isEmpty()) {
            throw new IllegalArgumentException("Los nombres del profesor son requeridos");
        }
        if (profesor.getApellidos() == null || profesor.getApellidos().trim().isEmpty()) {
            throw new IllegalArgumentException("Los apellidos del profesor son requeridos");
        }
        if (profesor.getEmail() == null || profesor.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("El email del profesor es requerido");
        }
        if (profesor.getCodigoProfesor() == null || profesor.getCodigoProfesor().trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo del profesor es requerido");
        }

        // Establecer activo por defecto
        profesor.setActivo(true);

        return profesorRepositoryPort.save(profesor);
    }

    @Override
    public Optional<Profesor> obtenerProfesorPorId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de profesor invalido");
        }
        return profesorRepositoryPort.findById(id);
    }

    @Override
    public List<Profesor> obtenerTodosLosProfesores() {
        return profesorRepositoryPort.findAll();
    }

    @Override
    public Profesor actualizarProfesor(Long id, Profesor profesor) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de profesor invalido");
        }

        // Verificar que el profesor existe
        Optional<Profesor> profesorExistente = profesorRepositoryPort.findById(id);
        if (profesorExistente.isEmpty()) {
            throw new IllegalArgumentException("Profesor no encontrado con ID: " + id);
        }

        // Validaciones de negocio
        if (profesor.getNombres() == null || profesor.getNombres().trim().isEmpty()) {
            throw new IllegalArgumentException("Los nombres del profesor son requeridos");
        }
        if (profesor.getApellidos() == null || profesor.getApellidos().trim().isEmpty()) {
            throw new IllegalArgumentException("Los apellidos del profesor son requeridos");
        }
        if (profesor.getEmail() == null || profesor.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("El email del profesor es requerido");
        }

        // Mantener el ID original
        profesor.setIdProfesor(id);
        return profesorRepositoryPort.save(profesor);
    }

    @Override
    public void eliminarProfesor(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de profesor invalido");
        }

        // Verificar que el profesor existe
        if (!profesorRepositoryPort.existsById(id)) {
            throw new IllegalArgumentException("Profesor no encontrado con ID: " + id);
        }

        profesorRepositoryPort.deleteById(id);
    }
}