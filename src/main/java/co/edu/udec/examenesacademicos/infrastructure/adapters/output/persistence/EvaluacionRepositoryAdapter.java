package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence;

import co.edu.udec.examenesacademicos.application.port.out.EvaluacionRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Evaluacion;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.connection.DatabaseConnection;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper.EvaluacionMapper;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EvaluacionRepositoryAdapter implements EvaluacionRepositoryPort {

    private final DataSource dataSource;
    private final EvaluacionMapper evaluacionMapper;

    public EvaluacionRepositoryAdapter(DataSource dataSource, EvaluacionMapper evaluacionMapper) {
        this.dataSource = dataSource;
        this.evaluacionMapper = evaluacionMapper;
    }

    public EvaluacionRepositoryAdapter(EvaluacionMapper evaluacionMapper) {
        this.dataSource = null;
        this.evaluacionMapper = evaluacionMapper;
    }

    private Connection getConnection() throws SQLException {
        if (dataSource != null) {
            return dataSource.getConnection();
        } else {
            return DatabaseConnection.getConnection();
        }
    }

    @Override
    public List<Evaluacion> findByAsignaturaId(Long asignaturaId) {
        String sql = "SELECT * FROM evaluaciones WHERE asignatura_id = ? ORDER BY fecha_creacion DESC";
        List<Evaluacion> evaluaciones = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, asignaturaId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                evaluaciones.add(mapResultSetToEvaluacion(rs));
            }

            return evaluaciones;

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar evaluaciones por asignatura: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Evaluacion> findById(Long id) {
        String sql = "SELECT * FROM evaluaciones WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSetToEvaluacion(rs));
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar evaluacion por ID: " + e.getMessage(), e);
        }
    }

    private Evaluacion mapResultSetToEvaluacion(ResultSet rs) throws SQLException {
        try {
            return EvaluacionMapper.toDomain(rs);
        } catch (Exception e) {
            // Fallback: mapeo manual corregido segun la clase Evaluacion real
            Evaluacion evaluacion = new Evaluacion();
            evaluacion.setId(rs.getLong("id"));
            evaluacion.setNombre(rs.getString("nombre")); // Ajusta segun columna BD
            evaluacion.setTipo(rs.getString("tipo")); // Ajusta segun columna BD
            evaluacion.setDescripcion(rs.getString("descripcion"));
            evaluacion.setPorcentaje(rs.getDouble("porcentaje"));

            // Manejo de fechas
            if (rs.getTimestamp("fecha_creacion") != null) {
                evaluacion.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
            }
            if (rs.getTimestamp("fecha_actualizacion") != null) {
                evaluacion.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion").toLocalDateTime());
            }

            evaluacion.setAsignaturaId(rs.getLong("asignatura_id"));
            return evaluacion;
        }
    }
}