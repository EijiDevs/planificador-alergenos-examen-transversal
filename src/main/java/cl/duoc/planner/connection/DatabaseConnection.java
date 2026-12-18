package cl.duoc.planner.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Holds the connection data and hands out connections. No other class has these values.
 * To use another database, change URL, USER and PASSWORD (see the README).
 */
public class DatabaseConnection {
    private static final String URL = "jdbc:oracle:thin:@localhost:1521/FREEPDB1";
    private static final String USER = "planner";
    private static final String PASSWORD = "123456789";

    private DatabaseConnection() {
    }

    /** Opens a new connection. Whoever opens it must close it. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Closes the connection if it is open; for code that cannot use try-with-resources. */
    public static void close(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException e) {
            System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
        }
    }
}
