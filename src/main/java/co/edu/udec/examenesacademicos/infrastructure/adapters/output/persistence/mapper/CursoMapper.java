package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.mapper;

import co.edu.udec.examenesacademicos.domain.model.Curso;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.entity.CursoEntity;
import org.springframework.stereotype.Component;

@Component
public class CursoMapper {

    public CursoEntity toEntity(Curso curso) {
        if (curso == null) {
            return null;
        }

        CursoEntity entity = new CursoEntity();
        entity.setIdCurso(curso.getIdCurso());
        entity.setNombreCurso(curso.getNombreCurso());
        entity.setDescripcionCurso(curso.getDescripcionCurso());
        entity.setAnioAcademico(curso.getAnioAcademico());
        entity.setSemestre(curso.getSemestre());
        entity.setCapacidadMaxima(curso.getCapacidadMaxima());

        return entity;
    }

    public Curso toDomain(CursoEntity entity) {
        if (entity == null) {
            return null;
        }

        return new Curso(
                entity.getIdCurso(),
                entity.getNombreCurso(),
                entity.getDescripcionCurso(),
                entity.getAnioAcademico(),
                entity.getSemestre(),
                entity.getCapacidadMaxima()
        );
    }
}