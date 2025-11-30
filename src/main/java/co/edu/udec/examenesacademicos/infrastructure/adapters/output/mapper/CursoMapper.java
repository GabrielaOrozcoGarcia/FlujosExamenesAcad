package co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper;

import co.edu.udec.examenesacademicos.domain.model.Curso;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CursoMapper {

    public static Curso toDomain(ResultSet rs) throws SQLException {
        Curso curso = new Curso();
        curso.setIdCurso(rs.getLong("id_curso"));
        curso.setNombreCurso(rs.getString("nombre_curso"));
        curso.setDescripcionCurso(rs.getString("descripcion_curso"));
        curso.setAnioAcademico(rs.getString("anio_academico"));
        curso.setSemestre(rs.getString("semestre"));
        curso.setCapacidadMaxima(rs.getInt("capacidad_maxima"));

        // La lista de asignaturas se carga por separado
        curso.setAsignaturas(null);

        return curso;
    }
}