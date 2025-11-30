package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.repository;


import co.edu.udec.examenesacademicos.application.port.out.AsignaturaRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Asignatura;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.connection.DatabaseConnection;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper.AsignaturaMapper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AsignaturaRepositoryJDBC implements AsignaturaRepositoryPort {

    @Override
    public Asignatura save(Asignatura asignatura) {
        String sql;
        boolean isNew = (asignatura.getIdAsignatura() == null);

        if (isNew) {
            sql = "INSERT INTO asignaturas (id_curso, id_profesor, nombre_asignatura, creditos, " +
                    "descripcion_asignatura, anio_academico, semestre, horario) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        } else {
            sql = "UPDATE asignaturas SET id_curso = ?, id_profesor = ?, nombre_asignatura = ?, " +
                    "creditos = ?, descripcion_asignatura = ?, anio_academico = ?, semestre = ?, " +
                    "horario = ? WHERE id_asignatura = ?";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, asignatura.getIdCurso());
            pstmt.setObject(2, asignatura.getIdProfesor()); // Puede ser null
            pstmt.setString(3, asignatura.getNombreAsignatura());
            pstmt.setInt(4, asignatura.getCreditos());
            pstmt.setString(5, asignatura.getDescripcionAsignatura());
            pstmt.setString(6, asignatura.getAnioAcademico());
            pstmt.setString(7, asignatura.getSemestre());
            pstmt.setString(8, asignatura.getHorario());

            if (!isNew) {
                pstmt.setLong(9, asignatura.getIdAsignatura());
            }

            int affectedRows = pstmt.executeUpdate();

            if (isNew && affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        asignatura.setIdAsignatura(generatedKeys.getLong(1));
                    }
                }
            }

            return asignatura;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar asignatura: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Asignatura> findById(Long id) {
        String sql = "SELECT * FROM asignaturas WHERE id_asignatura = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return Optional.of(AsignaturaMapper.toDomain(rs));
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar asignatura por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Asignatura> findAll() {
        String sql = "SELECT * FROM asignaturas ORDER BY nombre_asignatura";
        List<Asignatura> asignaturas = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                asignaturas.add(AsignaturaMapper.toDomain(rs));
            }

            return asignaturas;

        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener todas las asignaturas: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM asignaturas WHERE id_asignatura = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar asignatura: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsById(Long id) {
        String sql = "SELECT 1 FROM asignaturas WHERE id_asignatura = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            throw new RuntimeException("Error al verificar existencia de asignatura: " + e.getMessage(), e);
        }
    }
}
