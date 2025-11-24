package co.edu.udec.examenesacademicos.infrastructure.adapters.output.repository;

import co.edu.udec.examenesacademicos.infrastructure.adapters.output.entity.NotaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotaJpaRepository extends JpaRepository<NotaEntity, Long> {
    List<NotaEntity> findByEvaluacionId(Long evaluacionId);
    List<NotaEntity> findByEvaluacionIdAndEstudianteId(Long evaluacionId, Long estudianteId);
}