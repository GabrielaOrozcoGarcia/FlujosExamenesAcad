package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.repository;

import co.edu.udec.examenesacademicos.application.port.out.EvaluacionRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Evaluacion;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.connection.DatabaseConnection;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper.EvaluacionMapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EvaluacionRepositoryJDBC implements EvaluacionRepositoryPort {

    @Override
    public List<Evaluacion> findByAsignaturaId(Long asignaturaId) {
        String sql = "SELECT * FROM evaluaciones WHERE asignatura_id = ? ORDER BY fecha_creacion DESC";
        List<Evaluacion> evaluaciones = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, asignaturaId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                evaluaciones.add(EvaluacionMapper.toDomain(rs));
            }

            return evaluaciones;

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar evaluaciones por asignatura: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Evaluacion> findById(Long id) {
        String sql = "SELECT * FROM evaluaciones WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return Optional.of(EvaluacionMapper.toDomain(rs));
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar evaluacion por ID: " + e.getMessage(), e);
        }
    }
}