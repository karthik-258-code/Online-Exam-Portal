package Database;

import java.sql.*;

/** Rebuilds the in-memory test database from the real schema file. */
public final class TestDb {

    private TestDb() {
    }

    public static void reset() throws SQLException {
        update("DROP ALL OBJECTS");
        update("RUNSCRIPT FROM 'db/schema.sql'");
    }

    public static void update(String sql) throws SQLException {
        try (Connection c = DatabaseConnector.getConnection(); Statement s = c.createStatement()) {
            s.execute(sql);
        }
    }

    /** First column of the first row as text. */
    public static String value(String sql) throws SQLException {
        try (Connection c = DatabaseConnector.getConnection(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? rs.getString(1) : null;
        }
    }
}
