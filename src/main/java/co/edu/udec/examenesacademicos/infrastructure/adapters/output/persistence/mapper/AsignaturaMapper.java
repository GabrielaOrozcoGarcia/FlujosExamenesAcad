package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.mapper;

import co.edu.udec.examenesacademicos.domain.model.Asignatura;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.entity.AsignaturaEntity;
import org.springframework.stereotype.Component;

@Component
public class AsignaturaMapper {

    public AsignaturaEntity toEntity(Asignatura asignatura) {
        if (asignatura == null) {
            return null;
        }

        AsignaturaEntity entity = new AsignaturaEntity();
        entity.setIdAsignatura(asignatura.getIdAsignatura());
        entity.setIdCurso(asignatura.getIdCurso());
        entity.setIdProfesor(asignatura.getIdProfesor());
        entity.setNombreAsignatura(asignatura.getNombreAsignatura());
        entity.setCreditos(asignatura.getCreditos());
        entity.setDescripcionAsignatura(asignatura.getDescripcionAsignatura());
        entity.setAnioAcademico(asignatura.getAnioAcademico());
        entity.setSemestre(asignatura.getSemestre());
        entity.setHorario(asignatura.getHorario());

        return entity;
    }

    public Asignatura toDomain(AsignaturaEntity entity) {
        if (entity == null) {
            return null;
        }

        return new Asignatura(
                entity.getIdAsignatura(),
                entity.getIdCurso(),
                entity.getIdProfesor(),
                entity.getNombreAsignatura(),
                entity.getCreditos(),
                entity.getDescripcionAsignatura(),
                entity.getAnioAcademico(),
                entity.getSemestre(),
                entity.getHorario()
        );
    }
}