package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.repository;

import co.edu.udec.examenesacademicos.application.port.out.ProfesorRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Profesor;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.connection.DatabaseConnection;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper.ProfesorMapper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProfesorRepositoryJDBC implements ProfesorRepositoryPort {

    @Override
    public Profesor save(Profesor profesor) {
        String sql;
        boolean isNew = (profesor.getIdProfesor() == null);

        if (isNew) {
            sql = "INSERT INTO profesores (codigo_profesor, nombres, apellidos, email, telefono, " +
                    "especialidad, anios_experiencia, tipo_contrato, activo) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        } else {
            sql = "UPDATE profesores SET codigo_profesor = ?, nombres = ?, apellidos = ?, email = ?, " +
                    "telefono = ?, especialidad = ?, anios_experiencia = ?, tipo_contrato = ?, activo = ? " +
                    "WHERE id_profesor = ?";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, profesor.getCodigoProfesor());
            pstmt.setString(2, profesor.getNombres());
            pstmt.setString(3, profesor.getApellidos());
            pstmt.setString(4, profesor.getEmail());
            pstmt.setString(5, profesor.getTelefono());
            pstmt.setString(6, profesor.getEspecialidad());
            pstmt.setObject(7, profesor.getAniosExperiencia()); // Puede ser null
            pstmt.setString(8, profesor.getTipoContrato());
            pstmt.setBoolean(9, profesor.getActivo());

            if (!isNew) {
                pstmt.setLong(10, profesor.getIdProfesor());
            }

            int affectedRows = pstmt.executeUpdate();

            if (isNew && affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        profesor.setIdProfesor(generatedKeys.getLong(1));
                    }
                }
            }

            return profesor;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar profesor: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Profesor> findById(Long id) {
        String sql = "SELECT * FROM profesores WHERE id_profesor = ? AND activo = true";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return Optional.of(ProfesorMapper.toDomain(rs));
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar profesor por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Profesor> findAll() {
        String sql = "SELECT * FROM profesores WHERE activo = true ORDER BY apellidos, nombres";
        List<Profesor> profesores = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                profesores.add(ProfesorMapper.toDomain(rs));
            }

            return profesores;

        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener todos los profesores: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) {
        // En lugar de eliminar, marcamos como inactivo (soft delete)
        String sql = "UPDATE profesores SET activo = false WHERE id_profesor = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar profesor: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsById(Long id) {
        String sql = "SELECT 1 FROM profesores WHERE id_profesor = ? AND activo = true";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            throw new RuntimeException("Error al verificar existencia de profesor: " + e.getMessage(), e);
        }
    }

    @Override
    public void asignarProfesor(Long idAsignatura, Long idProfesor) {
        String sql = "UPDATE asignaturas SET id_profesor = ? WHERE id_asignatura = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, idProfesor);
            pstmt.setLong(2, idAsignatura);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al asignar profesor a asignatura: " + e.getMessage(), e);
        }
    }
}
