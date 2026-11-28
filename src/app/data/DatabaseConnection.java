package app.data;

import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseConnection {

    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/gestion_productos";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = AppConfig.get("DB_URL", "db.url", DEFAULT_URL);
        String user;
        String password;
        try {
            user = AppConfig.getRequired("DB_USER", "db.user");
            password = AppConfig.getRequired("DB_PASSWORD", "db.password");
        } catch (IllegalStateException exception) {
            throw new SQLException(exception.getMessage(), exception);
        }
        return DriverManager.getConnection(url, user, password);
    }

    public static void initializeSchema() throws SQLException, IOException {
        String schema = Files.readString(AppConfig.findProjectFile("db/schema.sql"));
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                for (String command : schema.split(";")) {
                    if (!command.isBlank()) {
                        statement.execute(command);
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    exception.addSuppressed(rollbackError);
                }
                throw exception;
            }
        }
    }
}
