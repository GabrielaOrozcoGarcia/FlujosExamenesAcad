package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.mapper;

import co.edu.udec.examenesacademicos.domain.model.Profesor;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.entity.ProfesorEntity;
import org.springframework.stereotype.Component;

@Component
public class ProfesorMapper {

    public ProfesorEntity toEntity(Profesor profesor) {
        if (profesor == null) {
            return null;
        }

        ProfesorEntity entity = new ProfesorEntity();
        entity.setIdProfesor(profesor.getIdProfesor());
        entity.setCodigoProfesor(profesor.getCodigoProfesor());
        entity.setNombres(profesor.getNombres());
        entity.setApellidos(profesor.getApellidos());
        entity.setEmail(profesor.getEmail());
        entity.setTelefono(profesor.getTelefono());
        entity.setEspecialidad(profesor.getEspecialidad());
        entity.setAñosExperiencia(profesor.getAñosExperiencia());
        entity.setTipoContrato(profesor.getTipoContrato());
        entity.setActivo(profesor.getActivo());

        return entity;
    }

    public Profesor toDomain(ProfesorEntity entity) {
        if (entity == null) {
            return null;
        }

        Profesor profesor = new Profesor();
        profesor.setIdProfesor(entity.getIdProfesor());
        profesor.setCodigoProfesor(entity.getCodigoProfesor());
        profesor.setNombres(entity.getNombres());
        profesor.setApellidos(entity.getApellidos());
        profesor.setEmail(entity.getEmail());
        profesor.setTelefono(entity.getTelefono());
        profesor.setEspecialidad(entity.getEspecialidad());
        profesor.setAñosExperiencia(entity.getAñosExperiencia());
        profesor.setTipoContrato(entity.getTipoContrato());
        profesor.setActivo(entity.getActivo());

        return profesor;
    }
}