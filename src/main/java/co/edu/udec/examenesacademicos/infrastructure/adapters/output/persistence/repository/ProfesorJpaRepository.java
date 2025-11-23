package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.repository;

import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.entity.ProfesorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfesorJpaRepository extends JpaRepository<ProfesorEntity, Long> {
    boolean existsByCodigoProfesor(String codigoProfesor);
    boolean existsByEmail(String email);
}