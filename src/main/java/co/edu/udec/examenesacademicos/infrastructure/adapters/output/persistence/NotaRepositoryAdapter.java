package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence;

import co.edu.udec.examenesacademicos.application.port.out.NotaRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Nota;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.connection.DatabaseConnection;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper.NotaMapper;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotaRepositoryAdapter implements NotaRepositoryPort {

    private final DataSource dataSource;
    private final NotaMapper notaMapper;

    public NotaRepositoryAdapter(DataSource dataSource, NotaMapper notaMapper) {
        this.dataSource = dataSource;
        this.notaMapper = notaMapper;
    }

    public NotaRepositoryAdapter(NotaMapper notaMapper) {
        this.dataSource = null;
        this.notaMapper = notaMapper;
    }

    private Connection getConnection() throws SQLException {
        if (dataSource != null) {
            return dataSource.getConnection();
        } else {
            return DatabaseConnection.getConnection();
        }
    }

    @Override
    public Nota save(Nota nota) {
        String sql = "INSERT INTO notas (valor, fecha_registro, grupo, evaluacion_id, estudiante_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setDouble(1, nota.getValor());
            pstmt.setTimestamp(2, Timestamp.valueOf(nota.getFechaRegistro()));
            pstmt.setString(3, nota.getGrupo());
            pstmt.setLong(4, nota.getEvaluacionId());
            pstmt.setLong(5, nota.getEstudianteId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        nota.setId(generatedKeys.getLong(1));
                    }
                }
            }

            return nota;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar nota: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Nota> saveAll(List<Nota> notas) {
        String sql = "INSERT INTO notas (valor, fecha_registro, grupo, evaluacion_id, estudiante_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            for (Nota nota : notas) {
                pstmt.setDouble(1, nota.getValor());
                pstmt.setTimestamp(2, Timestamp.valueOf(nota.getFechaRegistro()));
                pstmt.setString(3, nota.getGrupo());
                pstmt.setLong(4, nota.getEvaluacionId());
                pstmt.setLong(5, nota.getEstudianteId());
                pstmt.addBatch();
            }

            pstmt.executeBatch();

            // Obtener IDs generados
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                int index = 0;
                while (generatedKeys.next() && index < notas.size()) {
                    notas.get(index).setId(generatedKeys.getLong(1));
                    index++;
                }
            }

            return notas;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar notas masivamente: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Nota> findByEvaluacionId(Long evaluacionId) {
        String sql = "SELECT * FROM notas WHERE evaluacion_id = ?";
        List<Nota> notas = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, evaluacionId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                notas.add(mapResultSetToNota(rs));
            }

            return notas;

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar notas por evaluacion: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Nota> findByEvaluacionIdAndEstudianteId(Long evaluacionId, Long estudianteId) {
        String sql = "SELECT * FROM notas WHERE evaluacion_id = ? AND estudiante_id = ?";
        List<Nota> notas = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, evaluacionId);
            pstmt.setLong(2, estudianteId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                notas.add(mapResultSetToNota(rs));
            }

            return notas;

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar notas por evaluacion y estudiante: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM notas WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar nota: " + e.getMessage(), e);
        }
    }

    @Override
    public Nota findById(Long id) {
        String sql = "SELECT * FROM notas WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToNota(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar nota por ID: " + e.getMessage(), e);
        }
    }

    private Nota mapResultSetToNota(ResultSet rs) throws SQLException {
        try {
            return NotaMapper.toDomain(rs);
        } catch (Exception e) {
            // Fallback: mapeo manual 
            Nota nota = new Nota(
                    rs.getDouble("valor"),
                    rs.getTimestamp("fecha_registro").toLocalDateTime(),
                    rs.getString("grupo"),
                    rs.getLong("evaluacion_id"),
                    rs.getLong("estudiante_id")
            );
            nota.setId(rs.getLong("id"));
            return nota;
        }
    }
}