package co.edu.udec.examenesacademicos.domain.service;

import co.edu.udec.examenesacademicos.application.port.in.GestionCursoUseCase;
import co.edu.udec.examenesacademicos.application.port.out.CursoRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Curso;
import java.util.List;
import java.util.Optional;

public class GestionCursoService implements GestionCursoUseCase {

    private final CursoRepositoryPort cursoRepositoryPort;

    public GestionCursoService(CursoRepositoryPort cursoRepositoryPort) {
        this.cursoRepositoryPort = cursoRepositoryPort;
    }

    @Override
    public Curso crearCurso(Curso curso) {
        // Validaciones de negocio
        if (curso.getNombreCurso() == null || curso.getNombreCurso().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del curso es requerido");
        }
        if (curso.getAnioAcademico() == null || curso.getAnioAcademico().trim().isEmpty()) {
            throw new IllegalArgumentException("El anio academico es requerido");
        }
        if (curso.getSemestre() == null || curso.getSemestre().trim().isEmpty()) {
            throw new IllegalArgumentException("El semestre es requerido");
        }
        if (curso.getCapacidadMaxima() == null || curso.getCapacidadMaxima() <= 0) {
            throw new IllegalArgumentException("La capacidad maxima debe ser mayor a 0");
        }

        return cursoRepositoryPort.save(curso);
    }

    @Override
    public Optional<Curso> obtenerCursoPorId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de curso invalido");
        }
        return cursoRepositoryPort.findById(id);
    }

    @Override
    public List<Curso> obtenerTodosLosCursos() {
        return cursoRepositoryPort.findAll();
    }

    @Override
    public Curso actualizarCurso(Long id, Curso curso) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de curso invalido");
        }

        // Verificar que el curso existe
        Optional<Curso> cursoExistente = cursoRepositoryPort.findById(id);
        if (cursoExistente.isEmpty()) {
            throw new IllegalArgumentException("Curso no encontrado con ID: " + id);
        }

        // Validaciones de negocio
        if (curso.getNombreCurso() == null || curso.getNombreCurso().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del curso es requerido");
        }
        if (curso.getCapacidadMaxima() == null || curso.getCapacidadMaxima() <= 0) {
            throw new IllegalArgumentException("La capacidad maxima debe ser mayor a 0");
        }

        // Mantener el ID original
        curso.setIdCurso(id);
        return cursoRepositoryPort.save(curso);
    }

    @Override
    public void eliminarCurso(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de curso invalido");
        }

        // Verificar que el curso existe
        if (!cursoRepositoryPort.existsById(id)) {
            throw new IllegalArgumentException("Curso no encontrado con ID: " + id);
        }

        cursoRepositoryPort.deleteById(id);
    }

    @Override
    public List<Curso> obtenerCursosPorAnioYSemestre(String anioAcademico, String semestre) {
        if (anioAcademico == null || anioAcademico.trim().isEmpty()) {
            throw new IllegalArgumentException("El anio academico es requerido");
        }
        if (semestre == null || semestre.trim().isEmpty()) {
            throw new IllegalArgumentException("El semestre es requerido");
        }

        return cursoRepositoryPort.findByAnioAcademicoAndSemestre(anioAcademico, semestre);
    }
}