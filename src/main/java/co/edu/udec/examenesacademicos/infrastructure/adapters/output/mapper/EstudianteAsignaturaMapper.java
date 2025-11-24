package co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper;

import co.edu.udec.examenesacademicos.domain.model.EstudianteAsignatura;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.entity.EstudianteAsignaturaEntity;
import org.springframework.stereotype.Component;

@Component
public class EstudianteAsignaturaMapper {

    public EstudianteAsignaturaEntity toEntity(EstudianteAsignatura estudianteAsignatura) {
        if (estudianteAsignatura == null) return null;

        EstudianteAsignaturaEntity entity = new EstudianteAsignaturaEntity();
        entity.setId(estudianteAsignatura.getId());
        entity.setEstudianteId(estudianteAsignatura.getEstudianteId());
        entity.setAsignaturaId(estudianteAsignatura.getAsignaturaId());
        entity.setNombreEstudiante(estudianteAsignatura.getNombreEstudiante());
        entity.setCodigoEstudiante(estudianteAsignatura.getCodigoEstudiante());
        return entity;
    }

    public EstudianteAsignatura toDomain(EstudianteAsignaturaEntity entity) {
        if (entity == null) return null;

        EstudianteAsignatura estudianteAsignatura = new EstudianteAsignatura(
                entity.getEstudianteId(),
                entity.getAsignaturaId(),
                entity.getNombreEstudiante(),
                entity.getCodigoEstudiante()
        );
        estudianteAsignatura.setId(entity.getId());
        return estudianteAsignatura;
    }
}