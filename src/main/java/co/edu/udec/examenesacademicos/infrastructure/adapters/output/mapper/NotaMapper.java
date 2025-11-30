package co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper;

import co.edu.udec.examenesacademicos.domain.model.Nota;
import java.sql.ResultSet;
import java.sql.SQLException;

public class NotaMapper {

    public static Nota toDomain(ResultSet rs) throws SQLException {
        Nota nota = new Nota();
        nota.setId(rs.getLong("id"));
        nota.setValor(rs.getDouble("valor"));

        // Convertir Timestamp a LocalDateTime
        java.sql.Timestamp timestamp = rs.getTimestamp("fecha_registro");
        if (timestamp != null) {
            nota.setFechaRegistro(timestamp.toLocalDateTime());
        }

        nota.setGrupo(rs.getString("grupo"));
        nota.setEvaluacionId(rs.getLong("evaluacion_id"));
        nota.setEstudianteId(rs.getLong("estudiante_id"));
        return nota;
    }
}