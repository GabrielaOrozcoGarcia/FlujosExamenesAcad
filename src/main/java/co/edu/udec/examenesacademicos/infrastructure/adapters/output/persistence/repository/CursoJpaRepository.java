package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.repository;

import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.entity.CursoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CursoJpaRepository extends JpaRepository<CursoEntity, Long> {
    List<CursoEntity> findByAnioAcademicoAndSemestre(String anioAcademico, String semestre);
}