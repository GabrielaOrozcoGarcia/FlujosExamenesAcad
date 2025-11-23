package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence;

import co.edu.udec.examenesacademicos.application.port.out.ProfesorAsignaturaRepositoryPort;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.entity.ProfesorAsignaturaEntity;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.repository.ProfesorAsignaturaJpaRepository;
import org.springframework.stereotype.Component;

@Component
public class ProfesorAsignaturaRepositoryAdapter implements ProfesorAsignaturaRepositoryPort {

    private final ProfesorAsignaturaJpaRepository profesorAsignaturaJpaRepository;

    public ProfesorAsignaturaRepositoryAdapter(ProfesorAsignaturaJpaRepository profesorAsignaturaJpaRepository) {
        this.profesorAsignaturaJpaRepository = profesorAsignaturaJpaRepository;
    }

    @Override
    public void asignarProfesor(Long idAsignatura, Long idProfesor) {
        // Verificar si ya existe la asignación
        if (profesorAsignaturaJpaRepository.existsByIdProfesorAndIdAsignatura(idProfesor, idAsignatura)) {
            throw new RuntimeException("El profesor ya está asignado a esta asignatura");
        }

        // Crear y guardar la entidad de relación
        ProfesorAsignaturaEntity entity = new ProfesorAsignaturaEntity();
        entity.setIdProfesor(idProfesor);
        entity.setIdAsignatura(idAsignatura);
        entity.setTipoAsignacion("TITULAR");
        entity.setHorasSemanales(10);
        entity.setActivo(true);

        profesorAsignaturaJpaRepository.save(entity);
    }

    @Override
    public boolean existsByProfesorAndAsignatura(Long idProfesor, Long idAsignatura) {
        return profesorAsignaturaJpaRepository.existsByIdProfesorAndIdAsignatura(idProfesor, idAsignatura);
    }

    @Override
    public void eliminarAsignacion(Long idAsignatura, Long idProfesor) {
        profesorAsignaturaJpaRepository.deleteByIdProfesorAndIdAsignatura(idProfesor, idAsignatura);
    }
}