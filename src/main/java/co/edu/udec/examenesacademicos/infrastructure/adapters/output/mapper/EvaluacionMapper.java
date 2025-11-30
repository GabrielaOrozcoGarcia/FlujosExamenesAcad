package co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper;

import co.edu.udec.examenesacademicos.domain.model.Evaluacion;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EvaluacionMapper {

    public static Evaluacion toDomain(ResultSet rs) throws SQLException {
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setId(rs.getLong("id"));
        evaluacion.setNombre(rs.getString("nombre"));
        evaluacion.setTipo(rs.getString("tipo"));
        evaluacion.setDescripcion(rs.getString("descripcion"));
        evaluacion.setPorcentaje(rs.getDouble("porcentaje"));

        // Convertir Timestamps a LocalDateTime
        java.sql.Timestamp fechaCreacion = rs.getTimestamp("fecha_creacion");
        java.sql.Timestamp fechaActualizacion = rs.getTimestamp("fecha_actualizacion");

        if (fechaCreacion != null) {
            evaluacion.setFechaCreacion(fechaCreacion.toLocalDateTime());
        }
        if (fechaActualizacion != null) {
            evaluacion.setFechaActualizacion(fechaActualizacion.toLocalDateTime());
        }

        evaluacion.setAsignaturaId(rs.getLong("asignatura_id"));
        return evaluacion;
    }
}