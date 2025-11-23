package co.edu.udec.examenesacademicos.application.port.in;

import co.edu.udec.examenesacademicos.domain.model.Curso;
import java.util.List;
import java.util.Optional;

public interface GestionCursoUseCase {
    Curso crearCurso(Curso curso);
    Optional<Curso> obtenerCursoPorId(Long id);
    List<Curso> obtenerTodosLosCursos();
    Curso actualizarCurso(Long id, Curso curso);
    void eliminarCurso(Long id);
    List<Curso> obtenerCursosPorAnioYSemestre(String anioAcademico, String semestre);
}