package co.edu.udec.examenesacademicos.infrastructure.adapters.output.repository;

import co.edu.udec.examenesacademicos.infrastructure.adapters.output.entity.TemaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TemaJpaRepository extends JpaRepository<TemaEntity, Long> {
    List<TemaEntity> findByIdAsignatura(Long idAsignatura);
}