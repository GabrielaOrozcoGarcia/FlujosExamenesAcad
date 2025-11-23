package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.mapper;

import co.edu.udec.examenesacademicos.domain.model.Tema;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.entity.TemaEntity;
import org.springframework.stereotype.Component;

@Component
public class TemaMapper {

    public TemaEntity toEntity(Tema tema) {
        if (tema == null) {
            return null;
        }

        TemaEntity entity = new TemaEntity();
        entity.setIdTema(tema.getIdTema());
        entity.setIdAsignatura(tema.getIdAsignatura());
        entity.setNombreTema(tema.getNombreTema());
        entity.setDescripcionTema(tema.getDescripcionTema());
        entity.setRecursos(tema.getRecursos());
        entity.setNivelDificultadTema(tema.getNivelDificultadTema());

        return entity;
    }

    public Tema toDomain(TemaEntity entity) {
        if (entity == null) {
            return null;
        }

        return new Tema(
                entity.getIdTema(),
                entity.getIdAsignatura(),
                entity.getNombreTema(),
                entity.getDescripcionTema(),
                entity.getRecursos(),
                entity.getNivelDificultadTema()
        );
    }
}