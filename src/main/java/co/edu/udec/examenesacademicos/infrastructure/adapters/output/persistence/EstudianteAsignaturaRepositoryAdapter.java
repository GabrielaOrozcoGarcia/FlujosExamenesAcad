package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence;

import co.edu.udec.examenesacademicos.application.port.out.EstudianteAsignaturaRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.EstudianteAsignatura;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.connection.DatabaseConnection;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper.EstudianteAsignaturaMapper;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EstudianteAsignaturaRepositoryAdapter implements EstudianteAsignaturaRepositoryPort {

    private final DataSource dataSource;
    private final EstudianteAsignaturaMapper estudianteAsignaturaMapper;

    public EstudianteAsignaturaRepositoryAdapter(DataSource dataSource, EstudianteAsignaturaMapper estudianteAsignaturaMapper) {
        this.dataSource = dataSource;
        this.estudianteAsignaturaMapper = estudianteAsignaturaMapper;
    }

    public EstudianteAsignaturaRepositoryAdapter(EstudianteAsignaturaMapper estudianteAsignaturaMapper) {
        this.dataSource = null;
        this.estudianteAsignaturaMapper = estudianteAsignaturaMapper;
    }

    private Connection getConnection() throws SQLException {
        if (dataSource != null) {
            return dataSource.getConnection();
        } else {
            return DatabaseConnection.getConnection();
        }
    }

    @Override
    public List<EstudianteAsignatura> findByAsignaturaId(Long asignaturaId) {
        // Necesitamos hacer JOIN con la tabla estudiantes para obtener nombre y codigo
        String sql = "SELECT ea.*, e.nombre AS nombre_estudiante, e.codigo AS codigo_estudiante " +
                "FROM estudiante_asignatura ea " +
                "INNER JOIN estudiantes e ON ea.estudiante_id = e.id " +
                "WHERE ea.asignatura_id = ? AND ea.activo = true";

        List<EstudianteAsignatura> estudiantes = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, asignaturaId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                estudiantes.add(mapResultSetToEstudianteAsignatura(rs));
            }

            return estudiantes;

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar estudiantes por asignatura: " + e.getMessage(), e);
        }
    }

    private EstudianteAsignatura mapResultSetToEstudianteAsignatura(ResultSet rs) throws SQLException {
        try {
            return EstudianteAsignaturaMapper.toDomain(rs);
        } catch (Exception e) {
            // Fallback: mapeo manual segun la estructura REAL de tu clase
            EstudianteAsignatura estudianteAsignatura = new EstudianteAsignatura(
                    rs.getLong("estudiante_id"),
                    rs.getLong("asignatura_id"),
                    rs.getString("nombre_estudiante"),
                    rs.getString("codigo_estudiante")
            );
            estudianteAsignatura.setId(rs.getLong("id"));
            return estudianteAsignatura;
        }
    }
}