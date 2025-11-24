package co.edu.udec.examenesacademicos.infrastructure.adapters.output.repository;

import co.edu.udec.examenesacademicos.infrastructure.adapters.output.entity.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioJpaRepository extends JpaRepository<UsuarioEntity, Long> {
}