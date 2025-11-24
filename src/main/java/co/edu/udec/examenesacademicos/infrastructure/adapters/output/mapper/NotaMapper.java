// infrastructure/adapters/output/persistence/mapper/NotaMapper.java
package co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper;

import co.edu.udec.examenesacademicos.domain.model.Nota;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.entity.NotaEntity;
import org.springframework.stereotype.Component;

@Component
public class NotaMapper {

    public NotaEntity toEntity(Nota nota) {
        if (nota == null) return null;

        return new NotaEntity(
                nota.getValor(),
                nota.getFechaRegistro(),
                nota.getGrupo(),
                nota.getEvaluacionId(),
                nota.getEstudianteId()
        );
    }

    public Nota toDomain(NotaEntity entity) {
        if (entity == null) return null;

        Nota nota = new Nota(
                entity.getValor(),
                entity.getFechaRegistro(),
                entity.getGrupo(),
                entity.getEvaluacionId(),
                entity.getEstudianteId()
        );
        nota.setId(entity.getId());
        return nota;
    }
}