package co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper;

import co.edu.udec.examenesacademicos.domain.model.Evaluacion;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.entity.EvaluacionEntity;
import org.springframework.stereotype.Component;

@Component
public class EvaluacionMapper {

    public EvaluacionEntity toEntity(Evaluacion evaluacion) {
        if (evaluacion == null) return null;

        EvaluacionEntity entity = new EvaluacionEntity();
        entity.setId(evaluacion.getId());
        entity.setNombre(evaluacion.getNombre());
        entity.setTipo(evaluacion.getTipo());
        entity.setDescripcion(evaluacion.getDescripcion());
        entity.setPorcentaje(evaluacion.getPorcentaje());
        entity.setFechaCreacion(evaluacion.getFechaCreacion());
        entity.setFechaActualizacion(evaluacion.getFechaActualizacion());
        entity.setAsignaturaId(evaluacion.getAsignaturaId());
        return entity;
    }

    public Evaluacion toDomain(EvaluacionEntity entity) {
        if (entity == null) return null;

        Evaluacion evaluacion = new Evaluacion(
                entity.getNombre(),
                entity.getTipo(),
                entity.getDescripcion(),
                entity.getPorcentaje(),
                entity.getAsignaturaId()
        );
        evaluacion.setId(entity.getId());
        evaluacion.setFechaCreacion(entity.getFechaCreacion());
        evaluacion.setFechaActualizacion(entity.getFechaActualizacion());
        return evaluacion;
    }
}