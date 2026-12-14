package lab.essentials.jdbc.examples;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import lab.essentials.jdbc.db.Database;

public final class PreparedStatementExample {
    private PreparedStatementExample() {
    }

    public static void main(String[] args) throws SQLException {
        String sql = "SELECT name, base_salary FROM seller WHERE base_salary >= ? ORDER BY id";
        try (Connection connection = Database.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Parameter indexes, like ResultSet column indexes, start at 1.
            statement.setBigDecimal(1, new BigDecimal("5000.00"));
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    System.out.printf("%s: %s%n", rows.getString("name"), rows.getBigDecimal("base_salary"));
                }
            }
        }
    }
}
