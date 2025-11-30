package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence;

import co.edu.udec.examenesacademicos.application.port.out.UsuarioRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Usuario;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.connection.DatabaseConnection;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper.UsuarioMapper;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UsuarioRepositoryAdapter implements UsuarioRepositoryPort {

    private final DataSource dataSource;
    private final UsuarioMapper usuarioMapper;

    public UsuarioRepositoryAdapter(DataSource dataSource, UsuarioMapper usuarioMapper) {
        this.dataSource = dataSource;
        this.usuarioMapper = usuarioMapper;
    }

    public UsuarioRepositoryAdapter(UsuarioMapper usuarioMapper) {
        this.dataSource = null;
        this.usuarioMapper = usuarioMapper;
    }

    private Connection getConnection() throws SQLException {
        if (dataSource != null) {
            return dataSource.getConnection();
        } else {
            return DatabaseConnection.getConnection();
        }
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        String sql = "SELECT * FROM usuarios WHERE id = ? AND activo = true";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSetToUsuario(rs));
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar usuario por ID: " + e.getMessage(), e);
        }
    }

    private Usuario mapResultSetToUsuario(ResultSet rs) throws SQLException {
        try {
            return UsuarioMapper.toDomain(rs);
        } catch (Exception e) {
            // Fallback: mapeo manual
            Usuario usuario = new Usuario(
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("email"),
                    rs.getString("codigo"),
                    rs.getString("tipo")
            );
            usuario.setId(rs.getLong("id"));
            usuario.setActivo(rs.getBoolean("activo"));
            return usuario;
        }
    }
}