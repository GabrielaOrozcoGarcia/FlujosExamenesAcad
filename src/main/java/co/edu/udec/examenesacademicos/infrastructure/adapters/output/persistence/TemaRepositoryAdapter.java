package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence;

import co.edu.udec.examenesacademicos.application.port.out.TemaRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Tema;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.connection.DatabaseConnection;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper.TemaMapper;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TemaRepositoryAdapter implements TemaRepositoryPort {

    private final DataSource dataSource;
    private final TemaMapper temaMapper;

    public TemaRepositoryAdapter(DataSource dataSource, TemaMapper temaMapper) {
        this.dataSource = dataSource;
        this.temaMapper = temaMapper;
    }

    public TemaRepositoryAdapter(TemaMapper temaMapper) {
        this.dataSource = null;
        this.temaMapper = temaMapper;
    }

    private Connection getConnection() throws SQLException {
        if (dataSource != null) {
            return dataSource.getConnection();
        } else {
            return DatabaseConnection.getConnection();
        }
    }

    @Override
    public Tema save(Tema tema) {
        String sql;
        boolean isNew = (tema.getIdTema() == null);

        if (isNew) {
            sql = "INSERT INTO temas (id_asignatura, nombre_tema, descripcion_tema, recursos, nivel_dificultad_tema) " +
                    "VALUES (?, ?, ?, ?, ?)";
        } else {
            sql = "UPDATE temas SET id_asignatura = ?, nombre_tema = ?, descripcion_tema = ?, " +
                    "recursos = ?, nivel_dificultad_tema = ? WHERE id_tema = ?";
        }

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, tema.getIdAsignatura());
            pstmt.setString(2, tema.getNombreTema());
            pstmt.setString(3, tema.getDescripcionTema());
            pstmt.setString(4, tema.getRecursos());
            pstmt.setString(5, tema.getNivelDificultadTema());

            if (!isNew) {
                pstmt.setLong(6, tema.getIdTema());
            }

            int affectedRows = pstmt.executeUpdate();

            if (isNew && affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        tema.setIdTema(generatedKeys.getLong(1));
                    }
                }
            }

            return tema;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar tema: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Tema> findById(Long id) {
        String sql = "SELECT * FROM temas WHERE id_tema = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSetToTema(rs));
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar tema por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Tema> findByAsignaturaId(Long idAsignatura) {
        String sql = "SELECT * FROM temas WHERE id_asignatura = ? ORDER BY nombre_tema";
        List<Tema> temas = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, idAsignatura);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                temas.add(mapResultSetToTema(rs));
            }

            return temas;

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar temas por asignatura: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Tema> findAll() {
        String sql = "SELECT * FROM temas ORDER BY id_asignatura, nombre_tema";
        List<Tema> temas = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                temas.add(mapResultSetToTema(rs));
            }

            return temas;

        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener todos los temas: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM temas WHERE id_tema = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar tema: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsById(Long id) {
        String sql = "SELECT 1 FROM temas WHERE id_tema = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            throw new RuntimeException("Error al verificar existencia de tema: " + e.getMessage(), e);
        }
    }

    private Tema mapResultSetToTema(ResultSet rs) throws SQLException {
        try {
            return TemaMapper.toDomain(rs);
        } catch (Exception e) {
            // Fallback: mapeo manual
            return new Tema(
                    rs.getLong("id_tema"),
                    rs.getLong("id_asignatura"),
                    rs.getString("nombre_tema"),
                    rs.getString("descripcion_tema"),
                    rs.getString("recursos"),
                    rs.getString("nivel_dificultad_tema")
            );
        }
    }
}