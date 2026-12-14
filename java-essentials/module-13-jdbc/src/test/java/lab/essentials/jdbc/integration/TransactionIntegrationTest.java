package lab.essentials.jdbc.integration;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.UUID;
import lab.essentials.jdbc.dao.DaoFactory;
import lab.essentials.jdbc.db.Database;
import lab.essentials.jdbc.db.Transactions;
import lab.essentials.jdbc.model.Department;
import lab.essentials.jdbc.model.Seller;
import lab.essentials.jdbc.service.SellerRegistrationService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("mysql")
class TransactionIntegrationTest {
    @Test
    void commitsAcrossDaosAndRollsBackBothTablesOnAConstraintFailure() throws SQLException {
        try (Connection connection = Database.open()) {
            SellerRegistrationService service = new SellerRegistrationService(connection);
            String token = UUID.randomUUID().toString();
            Seller seller = service.register("Committed " + token, "Committed seller", token + "@example.test",
                    LocalDate.of(1990, 1, 1), new BigDecimal("5000.00"));
            try {
                assertTrue(connection.getAutoCommit());
                // A different session proves the first transaction really committed.
                try (Connection observer = Database.open()) {
                    assertEquals(seller, new DaoFactory(observer).createSellerDao().findById(seller.id()).orElseThrow());
                }
                String rejectedDepartment = "Rejected " + token;
                SQLException failure = assertThrows(SQLException.class, () -> service.register(
                        rejectedDepartment, "Duplicate email", seller.email(),
                        LocalDate.of(1991, 1, 1), new BigDecimal("5000.00")));
                assertTrue(failure.getSQLState().startsWith("23"));
                assertTrue(connection.getAutoCommit());
                assertFalse(new DaoFactory(connection).createDepartmentDao().findAll().stream()
                        .anyMatch(department -> department.name().equals(rejectedDepartment)));
            } finally {
                DaoFactory factory = new DaoFactory(connection);
                factory.createSellerDao().deleteById(seller.id());
                factory.createDepartmentDao().deleteById(seller.department().id());
            }
        }
    }

    @Test
    void runtimeFailureRollsBackAndNestedTransactionsAreRejected() throws SQLException {
        try (Connection connection = Database.open()) {
            String name = "Runtime rollback " + UUID.randomUUID();
            assertThrows(IllegalStateException.class, () -> Transactions.execute(connection, () -> {
                new DaoFactory(connection).createDepartmentDao().insert(new Department(null, name));
                throw new IllegalStateException("Business operation failed");
            }));
            assertTrue(connection.getAutoCommit());
            try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM department WHERE name = ?")) {
                statement.setString(1, name);
                try (ResultSet rows = statement.executeQuery()) {
                    assertTrue(rows.next());
                    assertEquals(0, rows.getInt(1));
                }
            }
            connection.setAutoCommit(false);
            try {
                assertThrows(SQLException.class, () -> Transactions.execute(connection, () -> null));
                assertFalse(connection.getAutoCommit());
            } finally {
                connection.rollback();
                connection.setAutoCommit(true);
            }
        }
    }
}
