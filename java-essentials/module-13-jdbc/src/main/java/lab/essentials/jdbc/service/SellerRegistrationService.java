package lab.essentials.jdbc.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Objects;
import lab.essentials.jdbc.dao.DaoFactory;
import lab.essentials.jdbc.db.Transactions;
import lab.essentials.jdbc.model.Department;
import lab.essentials.jdbc.model.Seller;

/** The service, not an individual DAO, defines the atomic business operation. */
public final class SellerRegistrationService {
    private final Connection connection;

    public SellerRegistrationService(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "connection");
    }

    public Seller register(String departmentName, String name, String email,
                           LocalDate birthDate, BigDecimal salary) throws SQLException {
        return Transactions.execute(connection, () -> {
            DaoFactory factory = new DaoFactory(connection);
            Department department = factory.createDepartmentDao().insert(new Department(null, departmentName));
            return factory.createSellerDao().insert(new Seller(null, name, email, birthDate, salary, department));
        });
    }
}
