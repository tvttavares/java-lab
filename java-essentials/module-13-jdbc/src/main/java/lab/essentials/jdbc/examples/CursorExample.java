package lab.essentials.jdbc.examples;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import lab.essentials.jdbc.db.Database;

public final class CursorExample {
    private CursorExample() {
    }

    /** Requires a fresh scrollable result set with a column named "name". Does not close it. */
    public static List<String> navigate(ResultSet rows) throws SQLException {
        List<String> trace = new ArrayList<>();
        if (rows.first()) {
            trace.add("first: " + rows.getString("name"));
        }
        if (rows.last()) {
            trace.add("last: " + rows.getString("name"));
        }
        if (rows.absolute(2)) {
            trace.add("absolute(2): " + rows.getString("name"));
            if (rows.relative(-1)) {
                trace.add("relative(-1): " + rows.getString("name"));
            }
        }
        rows.beforeFirst();
        while (rows.next()) {
            trace.add("next row " + rows.getRow() + ": " + rows.getString("name"));
        }
        rows.afterLast();
        if (rows.previous()) {
            trace.add("previous: " + rows.getString("name"));
        }
        if (rows.absolute(-1)) {
            trace.add("absolute(-1): " + rows.getString("name"));
        }
        return trace;
    }

    public static void main(String[] args) throws SQLException {
        try (Connection connection = Database.open()) {
            if (!connection.getMetaData().supportsResultSetConcurrency(
                    ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY)) {
                throw new SQLFeatureNotSupportedException("The driver does not support a read-only scrollable ResultSet");
            }
            try (Statement statement = connection.createStatement(
                    ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
                 ResultSet rows = statement.executeQuery("SELECT id, name FROM department ORDER BY id")) {
                navigate(rows).forEach(System.out::println);
            }
        }
    }
}
