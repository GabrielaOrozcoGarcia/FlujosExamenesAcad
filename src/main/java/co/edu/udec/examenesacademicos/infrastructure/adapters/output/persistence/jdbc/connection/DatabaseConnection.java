package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Configuracion directa en constantes
    private static final String URL = "jdbc:postgresql://localhost:5432/examenes_standalone";
    private static final String USERNAME = "postgres";
    private static final String PASSWORD = "gabriela12345";

    static {
        try {
            // Registrar el driver de PostgreSQL
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Error cargando el driver de PostgreSQL", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    // Metodo para probar la conexion
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Error probando conexion: " + e.getMessage());
            return false;
        }
    }
}
