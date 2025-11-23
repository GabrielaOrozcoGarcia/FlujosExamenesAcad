package co.edu.udec.examenesacademicos.application.port.out;

public interface ProfesorAsignaturaRepositoryPort {
    void asignarProfesor(Long idAsignatura, Long idProfesor);
    boolean existsByProfesorAndAsignatura(Long idProfesor, Long idAsignatura);
    void eliminarAsignacion(Long idAsignatura, Long idProfesor);
}