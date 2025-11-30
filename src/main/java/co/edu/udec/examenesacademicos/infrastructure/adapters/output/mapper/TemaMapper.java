package co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper;

import co.edu.udec.examenesacademicos.domain.model.Tema;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TemaMapper {

    public static Tema toDomain(ResultSet rs) throws SQLException {
        Tema tema = new Tema();
        tema.setIdTema(rs.getLong("id_tema"));
        tema.setIdAsignatura(rs.getLong("id_asignatura"));
        tema.setNombreTema(rs.getString("nombre_tema"));
        tema.setDescripcionTema(rs.getString("descripcion_tema"));
        tema.setRecursos(rs.getString("recursos"));
        tema.setNivelDificultadTema(rs.getString("nivel_dificultad_tema"));

        return tema;
    }
}