package lab.essentials.jdbc.examples;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import lab.essentials.jdbc.db.Database;

public final class StatementExample {
    private StatementExample() {
    }

    public static void main(String[] args) throws SQLException {
        // Statement is used only for fixed SQL here: never concatenate user input.
        try (Connection connection = Database.open();
             Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT id, name FROM department ORDER BY id")) {
            while (rows.next()) {
                System.out.printf("%d: %s%n", rows.getInt("id"), rows.getString("name"));
            }
        }
    }
}
