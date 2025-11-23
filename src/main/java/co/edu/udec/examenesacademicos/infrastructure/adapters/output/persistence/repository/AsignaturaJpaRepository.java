package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.repository;

import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.entity.AsignaturaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AsignaturaJpaRepository extends JpaRepository<AsignaturaEntity, Long> {
}