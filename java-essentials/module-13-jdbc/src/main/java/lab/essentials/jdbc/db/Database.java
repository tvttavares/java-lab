package lab.essentials.jdbc.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {
    private Database() {
    }

    /** Opens a fresh connection, not a global singleton. The caller must close it. */
    public static Connection open() throws SQLException {
        return open(DatabaseConfig.fromEnvironment());
    }

    public static Connection open(DatabaseConfig config) throws SQLException {
        return DriverManager.getConnection(config.url(), config.user(), config.password());
    }
}
