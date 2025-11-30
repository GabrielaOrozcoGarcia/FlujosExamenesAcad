package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence;

import co.edu.udec.examenesacademicos.application.port.out.AsignaturaRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Asignatura;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.connection.DatabaseConnection;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper.AsignaturaMapper;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class AsignaturaRepositoryAdapter implements AsignaturaRepositoryPort {

    private final DataSource dataSource;
    private final AsignaturaMapper asignaturaMapper;

    // Constructor para inyeccion de dependencias
    public AsignaturaRepositoryAdapter(DataSource dataSource, AsignaturaMapper asignaturaMapper) {
        this.dataSource = dataSource;
        this.asignaturaMapper = asignaturaMapper;
    }

    // Constructor alternativo si no usas DataSource
    public AsignaturaRepositoryAdapter(AsignaturaMapper asignaturaMapper) {
        this.dataSource = null; // Usara DatabaseConnection.getConnection()
        this.asignaturaMapper = asignaturaMapper;
    }

    private Connection getConnection() throws SQLException {
        if (dataSource != null) {
            return dataSource.getConnection();
        } else {
            return DatabaseConnection.getConnection();
        }
    }

    @Override
    public Asignatura save(Asignatura asignatura) {
        String sql;
        boolean isNew = (asignatura.getIdAsignatura() == null);

        if (isNew) {
            sql = "INSERT INTO asignaturas (id_curso, id_profesor, nombre_asignatura, creditos, "
                    + "descripcion_asignatura, anio_academico, semestre, horario) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        } else {
            sql = "UPDATE asignaturas SET id_curso = ?, id_profesor = ?, nombre_asignatura = ?, "
                    + "creditos = ?, descripcion_asignatura = ?, anio_academico = ?, semestre = ?, "
                    + "horario = ? WHERE id_asignatura = ?";
        }

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, asignatura.getIdCurso());

            // Manejo de id_profesor que puede ser null
            if (asignatura.getIdProfesor() != null) {
                pstmt.setLong(2, asignatura.getIdProfesor());
            } else {
                pstmt.setNull(2, Types.BIGINT);
            }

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

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                // Usando el mapper que funciona con ResultSet
                return Optional.of(mapResultSetToAsignatura(rs));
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

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                asignaturas.add(mapResultSetToAsignatura(rs));
            }

            return asignaturas;

        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener todas las asignaturas: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM asignaturas WHERE id_asignatura = ?";

        try (Connection conn = getConnection();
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

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            throw new RuntimeException("Error al verificar existencia de asignatura: " + e.getMessage(), e);
        }
    }

    /**
     * Metodo para mapear ResultSet a Asignatura
     * Puede usar el AsignaturaMapper.toDomain(ResultSet) si esta disponible
     * o implementar el mapeo manualmente
     */
    private Asignatura mapResultSetToAsignatura(ResultSet rs) throws SQLException {
        try {
            // Intenta usar el mapper estatico si existe
            return AsignaturaMapper.toDomain(rs);
        } catch (Exception e) {
            // Fallback: mapeo manual
            return new Asignatura(
                    rs.getLong("id_asignatura"),
                    rs.getLong("id_curso"),
                    rs.getObject("id_profesor") != null ? rs.getLong("id_profesor") : null,
                    rs.getString("nombre_asignatura"),
                    rs.getInt("creditos"),
                    rs.getString("descripcion_asignatura"),
                    rs.getString("anio_academico"),
                    rs.getString("semestre"),
                    rs.getString("horario")
            );
        }
    }
}