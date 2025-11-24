package co.edu.udec.examenesacademicos.infrastructure.adapters.output.repository;

import co.edu.udec.examenesacademicos.infrastructure.adapters.output.entity.ProfesorAsignaturaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfesorAsignaturaJpaRepository extends JpaRepository<ProfesorAsignaturaEntity, Long> {
    boolean existsByIdProfesorAndIdAsignatura(Long idProfesor, Long idAsignatura);
    void deleteByIdProfesorAndIdAsignatura(Long idProfesor, Long idAsignatura);
}