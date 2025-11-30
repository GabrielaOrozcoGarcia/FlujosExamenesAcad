package co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper;


import co.edu.udec.examenesacademicos.domain.model.Usuario;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioMapper {

    public static Usuario toDomain(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getLong("id"));
        usuario.setNombre(rs.getString("nombre"));
        usuario.setApellido(rs.getString("apellido"));
        usuario.setEmail(rs.getString("email"));
        usuario.setCodigo(rs.getString("codigo"));
        usuario.setTipo(rs.getString("tipo"));
        usuario.setActivo(rs.getBoolean("activo"));
        return usuario;
    }
}