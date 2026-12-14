package lab.essentials.jdbc.examples;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.UUID;
import lab.essentials.jdbc.dao.DaoFactory;
import lab.essentials.jdbc.db.Database;
import lab.essentials.jdbc.model.Seller;
import lab.essentials.jdbc.service.SellerRegistrationService;

public final class TransactionExample {
    private TransactionExample() {
    }

    public static void main(String[] args) throws SQLException {
        try (Connection connection = Database.open()) {
            SellerRegistrationService service = new SellerRegistrationService(connection);
            String token = UUID.randomUUID().toString();
            Seller committed = service.register("Committed " + token, "Transaction seller", token + "@example.test",
                    LocalDate.of(1990, 1, 1), new BigDecimal("4000.00"));
            System.out.println("Committed department and seller: " + committed);

            String rolledBackName = "Rolled back " + token;
            try {
                service.register(rolledBackName, "Duplicate email", committed.email(),
                        LocalDate.of(1991, 1, 1), new BigDecimal("4000.00"));
                throw new IllegalStateException("Expected the duplicate email constraint to reject this transaction");
            } catch (SQLIntegrityConstraintViolationException expected) {
                // This failure is intentional: report it rather than silently pretending the insert succeeded.
                System.out.printf("Expected constraint failure; SQLState=%s, vendor code=%d%n",
                        expected.getSQLState(), expected.getErrorCode());
                if (expected.getSuppressed().length != 0) {
                    throw expected;
                }
            }
            boolean departmentSurvived = new DaoFactory(connection).createDepartmentDao().findAll().stream()
                    .anyMatch(department -> department.name().equals(rolledBackName));
            if (departmentSurvived) {
                throw new IllegalStateException("Rollback failed to remove the newly inserted department");
            }
            System.out.println("Rollback removed the second department; auto-commit restored: " + connection.getAutoCommit());
            System.out.println("The first committed pair remains in MySQL for inspection.");
        }
    }
}
