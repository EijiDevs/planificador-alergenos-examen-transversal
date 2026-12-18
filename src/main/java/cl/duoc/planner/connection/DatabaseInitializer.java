package cl.duoc.planner.connection;

import cl.duoc.planner.dao.PersistenceException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Prepares the database when the application starts: if the tables do not exist yet,
 * it runs database/schema.sql (tables and allergen catalog) and then database/seed.sql (the case's test data).
 */
public class DatabaseInitializer {
    private static final String[] SCRIPTS = {"/database/schema.sql", "/database/seed.sql"};

    private DatabaseInitializer() {
    }

    public static void initialize() throws PersistenceException {
        try (Connection con = DatabaseConnection.getConnection()) {
            if (tablesExist(con)) {
                return;
            }
            for (String script : SCRIPTS) {
                for (String sql : readStatements(script)) {
                    try (Statement st = con.createStatement()) {
                        st.execute(sql);
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo conectar ni preparar la base de datos: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new PersistenceException("No se pudo leer el script de la base de datos.", e);
        }
    }

    private static boolean tablesExist(Connection con) throws SQLException {
        String sql = "SELECT COUNT(*) FROM user_tables WHERE table_name = 'PRODUCTO'";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    /** Splits the script into statements: drops comment lines and cuts at each semicolon. */
    private static List<String> readStatements(String resource) throws IOException {
        StringBuilder script = new StringBuilder();
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IOException("No se encontró " + resource);
            }
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                if (!line.trim().startsWith("--")) {
                    script.append(line).append('\n');
                }
            }
        }

        List<String> statements = new ArrayList<>();
        for (String sql : script.toString().split(";")) {
            if (!sql.isBlank()) {
                statements.add(sql.trim());
            }
        }
        return statements;
    }
}
