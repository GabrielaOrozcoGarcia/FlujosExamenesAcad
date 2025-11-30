package co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper;

import co.edu.udec.examenesacademicos.domain.model.Profesor;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProfesorMapper {

    public static Profesor toDomain(ResultSet rs) throws SQLException {
        Profesor profesor = new Profesor();
        profesor.setIdProfesor(rs.getLong("id_profesor"));
        profesor.setCodigoProfesor(rs.getString("codigo_profesor"));
        profesor.setNombres(rs.getString("nombres"));
        profesor.setApellidos(rs.getString("apellidos"));
        profesor.setEmail(rs.getString("email"));
        profesor.setTelefono(rs.getString("telefono"));
        profesor.setEspecialidad(rs.getString("especialidad"));
        profesor.setAniosExperiencia(rs.getInt("anios_experiencia"));
        profesor.setTipoContrato(rs.getString("tipo_contrato"));
        profesor.setActivo(rs.getBoolean("activo"));

        // La lista de asignaturas se carga por separado
        profesor.setAsignaturasImpartidas(null);

        return profesor;
    }
}