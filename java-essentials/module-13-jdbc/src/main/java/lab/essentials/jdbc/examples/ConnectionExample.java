package lab.essentials.jdbc.examples;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import lab.essentials.jdbc.db.Database;

public final class ConnectionExample {
    private ConnectionExample() {
    }

    public static void main(String[] args) throws SQLException {
        // Closing this scope releases the physical connection, even if a query fails.
        try (Connection connection = Database.open()) {
            DatabaseMetaData metadata = connection.getMetaData();
            System.out.println("Database: " + metadata.getDatabaseProductName() + " " + metadata.getDatabaseProductVersion());
            System.out.println("Driver: " + metadata.getDriverName() + " " + metadata.getDriverVersion());
            System.out.println("Auto-commit: " + connection.getAutoCommit());
            System.out.println("Isolation level: " + connection.getTransactionIsolation());
            System.out.println("Connection valid: " + connection.isValid(2));
        }
    }
}
