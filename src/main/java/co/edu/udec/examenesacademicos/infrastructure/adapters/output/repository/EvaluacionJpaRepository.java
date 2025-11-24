package co.edu.udec.examenesacademicos.infrastructure.adapters.output.repository;

import co.edu.udec.examenesacademicos.infrastructure.adapters.output.entity.EvaluacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvaluacionJpaRepository extends JpaRepository<EvaluacionEntity, Long> {
    List<EvaluacionEntity> findByAsignaturaId(Long asignaturaId);
}