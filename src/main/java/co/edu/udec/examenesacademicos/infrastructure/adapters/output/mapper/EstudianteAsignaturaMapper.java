package co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper;

import co.edu.udec.examenesacademicos.domain.model.EstudianteAsignatura;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EstudianteAsignaturaMapper {

    public static EstudianteAsignatura toDomain(ResultSet rs) throws SQLException {
        EstudianteAsignatura estudianteAsignatura = new EstudianteAsignatura();
        estudianteAsignatura.setId(rs.getLong("id"));
        estudianteAsignatura.setEstudianteId(rs.getLong("estudiante_id"));
        estudianteAsignatura.setAsignaturaId(rs.getLong("asignatura_id"));
        estudianteAsignatura.setNombreEstudiante(rs.getString("nombre_estudiante"));
        estudianteAsignatura.setCodigoEstudiante(rs.getString("codigo_estudiante"));
        return estudianteAsignatura;
    }
}