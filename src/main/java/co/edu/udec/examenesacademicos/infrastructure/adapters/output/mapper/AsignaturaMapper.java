package co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper;

import co.edu.udec.examenesacademicos.domain.model.Asignatura;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AsignaturaMapper {

    public static Asignatura toDomain(ResultSet rs) throws SQLException {
        Asignatura asignatura = new Asignatura();
        asignatura.setIdAsignatura(rs.getLong("id_asignatura"));
        asignatura.setIdCurso(rs.getLong("id_curso"));
        asignatura.setIdProfesor(rs.getLong("id_profesor"));
        asignatura.setNombreAsignatura(rs.getString("nombre_asignatura"));
        asignatura.setCreditos(rs.getInt("creditos"));
        asignatura.setDescripcionAsignatura(rs.getString("descripcion_asignatura"));
        asignatura.setAnioAcademico(rs.getString("anio_academico"));
        asignatura.setSemestre(rs.getString("semestre"));
        asignatura.setHorario(rs.getString("horario"));

        // Las listas de temas y profesores se cargan por separado
        asignatura.setTemas(null);
        asignatura.setProfesoresAsignados(null);

        return asignatura;
    }
}