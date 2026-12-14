package lab.essentials.jdbc.db;

import java.sql.Connection;
import java.sql.SQLException;

public final class Transactions {
    private Transactions() {
    }

    @FunctionalInterface
    public interface SqlWork<T> {
        T execute() throws SQLException;
    }

    /**
     * Owns one transaction on a caller-owned connection. Nested transactions are rejected.
     * DAOs participating in the work must all receive this same connection.
     */
    public static <T> T execute(Connection connection, SqlWork<T> work) throws SQLException {
        if (!connection.getAutoCommit()) {
            throw new SQLException("An auto-commit connection is required; nested transactions are not supported");
        }
        connection.setAutoCommit(false);
        Throwable failure = null;
        boolean safeToRestore = true;
        try {
            T result = work.execute();
            connection.commit();
            return result;
        } catch (SQLException | RuntimeException | Error exception) {
            failure = exception;
            try {
                connection.rollback();
            } catch (SQLException rollbackFailure) {
                exception.addSuppressed(rollbackFailure);
                // Enabling auto-commit here could commit a transaction whose rollback failed.
                safeToRestore = false;
            }
            throw exception;
        } finally {
            if (safeToRestore) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException restoreFailure) {
                    if (failure != null) {
                        failure.addSuppressed(restoreFailure);
                    } else {
                        throw restoreFailure;
                    }
                }
            }
        }
    }
}
