package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.repository;


import co.edu.udec.examenesacademicos.application.port.out.ProfesorAsignaturaRepositoryPort;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.connection.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class ProfesorAsignaturaRepositoryJDBC implements ProfesorAsignaturaRepositoryPort {

    @Override
    public void asignarProfesor(Long idAsignatura, Long idProfesor) {
        String sql = "INSERT INTO profesores_asignaturas (id_profesor, id_asignatura, fecha_asignacion, tipo_asignacion, activo) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, idProfesor);
            pstmt.setLong(2, idAsignatura);
            pstmt.setTimestamp(3, java.sql.Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setString(4, "TITULAR"); // Valor por defecto
            pstmt.setBoolean(5, true);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al asignar profesor a asignatura: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByProfesorAndAsignatura(Long idProfesor, Long idAsignatura) {
        String sql = "SELECT 1 FROM profesores_asignaturas WHERE id_profesor = ? AND id_asignatura = ? AND activo = true";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, idProfesor);
            pstmt.setLong(2, idAsignatura);
            ResultSet rs = pstmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            throw new RuntimeException("Error al verificar asignacion de profesor: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminarAsignacion(Long idAsignatura, Long idProfesor) {
        String sql = "UPDATE profesores_asignaturas SET activo = false WHERE id_asignatura = ? AND id_profesor = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, idAsignatura);
            pstmt.setLong(2, idProfesor);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar asignacion de profesor: " + e.getMessage(), e);
        }
    }
}
