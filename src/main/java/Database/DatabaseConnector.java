package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens connections using EXAM_DB_URL, EXAM_DB_USER and EXAM_DB_PASSWORD. */
public class DatabaseConnector {

    private static final String DEFAULT_URL = "jdbc:oracle:thin:@//localhost:1521/XEPDB1";

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("EXAM_DB_URL", DEFAULT_URL);
        return DriverManager.getConnection(url, required("EXAM_DB_USER"), required("EXAM_DB_PASSWORD"));
    }

    private static String required(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new SQLException("Set the " + name + " environment variable");
        }
        return value;
    }
}
