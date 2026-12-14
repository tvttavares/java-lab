package lab.essentials.jdbc.db;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransactionsTest {
    @Test
    void commitsAndRestoresAutoCommitInOrder() throws SQLException {
        List<String> calls = new ArrayList<>();
        assertEquals("done", Transactions.execute(connection(calls, Map.of()), () -> "done"));
        assertEquals(List.of("getAutoCommit", "setAutoCommit(false)", "commit", "setAutoCommit(true)"), calls);
    }

    @Test
    void preservesOriginalFailureAndDoesNotEnableAutoCommitAfterRollbackFails() {
        SQLException original = new SQLException("work failed");
        SQLException rollback = new SQLException("rollback failed");
        List<String> calls = new ArrayList<>();
        SQLException actual = assertThrows(SQLException.class,
                () -> Transactions.execute(connection(calls, Map.of("rollback", rollback)), () -> {
                    throw original;
                }));
        assertSame(original, actual);
        assertSame(rollback, actual.getSuppressed()[0]);
        assertEquals(List.of("getAutoCommit", "setAutoCommit(false)", "rollback"), calls);
    }

    @Test
    void rollsBackRuntimeFailuresAndDoesNotMaskThemWithRestoreErrors() {
        IllegalStateException original = new IllegalStateException("business validation failed");
        SQLException restore = new SQLException("restore failed");
        List<String> calls = new ArrayList<>();
        IllegalStateException actual = assertThrows(IllegalStateException.class,
                () -> Transactions.execute(connection(calls, Map.of("setAutoCommit(true)", restore)), () -> {
                    throw original;
                }));
        assertSame(original, actual);
        assertSame(restore, actual.getSuppressed()[0]);
        assertEquals(List.of("getAutoCommit", "setAutoCommit(false)", "rollback", "setAutoCommit(true)"), calls);
    }

    @Test
    void reportsRestoreFailureEvenWhenCommitSucceeded() {
        SQLException restore = new SQLException("restore failed after commit");
        assertSame(restore, assertThrows(SQLException.class,
                () -> Transactions.execute(connection(new ArrayList<>(), Map.of("setAutoCommit(true)", restore)),
                        () -> "already committed")));
    }

    /** A narrow JDBC test double records transaction calls; SQL behavior is tested against real MySQL. */
    private static Connection connection(List<String> calls, Map<String, SQLException> failures) {
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(), new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    String call = method.getName();
                    if (call.equals("setAutoCommit")) {
                        call += "(" + args[0] + ")";
                    }
                    calls.add(call);
                    if (failures.containsKey(call)) {
                        throw failures.get(call);
                    }
                    if (call.equals("getAutoCommit")) {
                        return true;
                    }
                    if (method.getReturnType() == void.class) {
                        return null;
                    }
                    throw new UnsupportedOperationException("Unexpected JDBC method: " + call);
                });
    }
}
