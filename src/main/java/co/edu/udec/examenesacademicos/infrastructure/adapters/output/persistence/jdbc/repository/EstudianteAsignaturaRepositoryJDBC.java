package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.repository;

import co.edu.udec.examenesacademicos.application.port.out.EstudianteAsignaturaRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.EstudianteAsignatura;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.connection.DatabaseConnection;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper.EstudianteAsignaturaMapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EstudianteAsignaturaRepositoryJDBC implements EstudianteAsignaturaRepositoryPort {

    @Override
    public List<EstudianteAsignatura> findByAsignaturaId(Long asignaturaId) {
        String sql = "SELECT * FROM estudiante_asignatura WHERE asignatura_id = ? AND activo = true";
        List<EstudianteAsignatura> estudiantes = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, asignaturaId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                estudiantes.add(EstudianteAsignaturaMapper.toDomain(rs));
            }

            return estudiantes;

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar estudiantes por asignatura: " + e.getMessage(), e);
        }
    }
}
