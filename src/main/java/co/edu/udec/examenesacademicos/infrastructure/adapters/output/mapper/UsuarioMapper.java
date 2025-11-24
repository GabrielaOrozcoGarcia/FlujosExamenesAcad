package co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper;

import co.edu.udec.examenesacademicos.domain.model.Usuario;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.entity.UsuarioEntity;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public UsuarioEntity toEntity(Usuario usuario) {
        if (usuario == null) return null;

        UsuarioEntity entity = new UsuarioEntity();
        entity.setId(usuario.getId());
        entity.setNombre(usuario.getNombre());
        entity.setApellido(usuario.getApellido());
        entity.setEmail(usuario.getEmail());
        entity.setCodigo(usuario.getCodigo());
        entity.setTipo(usuario.getTipo());
        entity.setActivo(usuario.getActivo());
        return entity;
    }

    public Usuario toDomain(UsuarioEntity entity) {
        if (entity == null) return null;

        Usuario usuario = new Usuario(
                entity.getNombre(),
                entity.getApellido(),
                entity.getEmail(),
                entity.getCodigo(),
                entity.getTipo()
        );
        usuario.setId(entity.getId());
        usuario.setActivo(entity.getActivo());
        return usuario;
    }
}