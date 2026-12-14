package lab.essentials.jdbc.examples;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import lab.essentials.jdbc.db.Database;
import lab.essentials.jdbc.db.Transactions;

public final class BatchExample {
    private BatchExample() {
    }

    /** Batches do not imply atomicity: the caller supplies the transaction boundary. */
    public static int[] insertDepartments(Connection connection, List<String> names) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("INSERT INTO department (name) VALUES (?)")) {
            for (String name : names) {
                statement.setString(1, name);
                statement.addBatch();
            }
            return statement.executeBatch();
        }
    }

    public static void main(String[] args) throws SQLException {
        try (Connection connection = Database.open()) {
            String token = UUID.randomUUID().toString();
            int[] counts = Transactions.execute(connection,
                    () -> insertDepartments(connection, List.of("Batch A " + token, "Batch B " + token)));
            System.out.println("Committed batch update counts: " + Arrays.toString(counts));
        }
    }
}
