package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence;

import co.edu.udec.examenesacademicos.application.port.out.CursoRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Curso;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.connection.DatabaseConnection;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper.CursoMapper;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CursoRepositoryAdapter implements CursoRepositoryPort {

    private final DataSource dataSource;
    private final CursoMapper cursoMapper;

    // Constructor para inyeccion de dependencias
    public CursoRepositoryAdapter(DataSource dataSource, CursoMapper cursoMapper) {
        this.dataSource = dataSource;
        this.cursoMapper = cursoMapper;
    }

    // Constructor alternativo si no usas DataSource
    public CursoRepositoryAdapter(CursoMapper cursoMapper) {
        this.dataSource = null; // Usara DatabaseConnection.getConnection()
        this.cursoMapper = cursoMapper;
    }

    private Connection getConnection() throws SQLException {
        if (dataSource != null) {
            return dataSource.getConnection();
        } else {
            return DatabaseConnection.getConnection();
        }
    }

    @Override
    public Curso save(Curso curso) {
        String sql;
        boolean isNew = (curso.getIdCurso() == null);

        if (isNew) {
            sql = "INSERT INTO cursos (nombre_curso, descripcion_curso, anio_academico, semestre, capacidad_maxima) " +
                    "VALUES (?, ?, ?, ?, ?)";
        } else {
            sql = "UPDATE cursos SET nombre_curso = ?, descripcion_curso = ?, anio_academico = ?, " +
                    "semestre = ?, capacidad_maxima = ? WHERE id_curso = ?";
        }

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, curso.getNombreCurso());
            pstmt.setString(2, curso.getDescripcionCurso());
            pstmt.setString(3, curso.getAnioAcademico());
            pstmt.setString(4, curso.getSemestre());
            pstmt.setInt(5, curso.getCapacidadMaxima());

            if (!isNew) {
                pstmt.setLong(6, curso.getIdCurso());
            }

            int affectedRows = pstmt.executeUpdate();

            if (isNew && affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        curso.setIdCurso(generatedKeys.getLong(1));
                    }
                }
            }

            return curso;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar curso: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Curso> findById(Long id) {
        String sql = "SELECT * FROM cursos WHERE id_curso = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSetToCurso(rs));
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar curso por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Curso> findAll() {
        String sql = "SELECT * FROM cursos ORDER BY anio_academico DESC, semestre, nombre_curso";
        List<Curso> cursos = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                cursos.add(mapResultSetToCurso(rs));
            }

            return cursos;

        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener todos los cursos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Curso> findByAnioAcademicoAndSemestre(String anioAcademico, String semestre) {
        String sql = "SELECT * FROM cursos WHERE anio_academico = ? AND semestre = ? ORDER BY nombre_curso";
        List<Curso> cursos = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, anioAcademico);
            pstmt.setString(2, semestre);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                cursos.add(mapResultSetToCurso(rs));
            }

            return cursos;

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar cursos por año y semestre: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM cursos WHERE id_curso = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar curso: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsById(Long id) {
        String sql = "SELECT 1 FROM cursos WHERE id_curso = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            throw new RuntimeException("Error al verificar existencia de curso: " + e.getMessage(), e);
        }
    }

    /**
     * Metodo para mapear ResultSet a Curso
     * Puede usar el CursoMapper.toDomain(ResultSet) si esta disponible
     * o implementar el mapeo manualmente
     */
    private Curso mapResultSetToCurso(ResultSet rs) throws SQLException {
        try {
            // Intenta usar el mapper estatico si existe
            return CursoMapper.toDomain(rs);
        } catch (Exception e) {
            // Fallback: mapeo manual
            return new Curso(
                    rs.getLong("id_curso"),
                    rs.getString("nombre_curso"),
                    rs.getString("descripcion_curso"),
                    rs.getString("anio_academico"),
                    rs.getString("semestre"),
                    rs.getInt("capacidad_maxima")
            );
        }
    }
}