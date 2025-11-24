package co.edu.udec.examenesacademicos.infrastructure.adapters.output.repository;

import co.edu.udec.examenesacademicos.infrastructure.adapters.output.entity.EstudianteAsignaturaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EstudianteAsignaturaJpaRepository extends JpaRepository<EstudianteAsignaturaEntity, Long> {
    List<EstudianteAsignaturaEntity> findByAsignaturaId(Long asignaturaId);
}