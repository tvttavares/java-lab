package lab.essentials.jdbc.integration;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.UUID;
import lab.essentials.jdbc.dao.DaoFactory;
import lab.essentials.jdbc.dao.DepartmentDao;
import lab.essentials.jdbc.dao.SellerDao;
import lab.essentials.jdbc.db.Database;
import lab.essentials.jdbc.model.Department;
import lab.essentials.jdbc.model.Seller;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("mysql")
class DaoIntegrationTest {
    private Connection connection;
    private DepartmentDao departments;
    private SellerDao sellers;

    @BeforeEach
    void openTransaction() throws SQLException {
        connection = Database.open();
        connection.setAutoCommit(false);
        DaoFactory factory = new DaoFactory(connection);
        departments = factory.createDepartmentDao();
        sellers = factory.createSellerDao();
    }

    @AfterEach
    void rollBackTestData() throws SQLException {
        if (connection != null) {
            try (Connection current = connection) {
                current.rollback();
            }
        }
    }

    @Test
    void departmentCrudUsesGeneratedKeysAndRepresentsMissingRowsExplicitly() throws SQLException {
        Department department = departments.insert(new Department(null, "Integration department"));
        assertTrue(department.id() > 0);
        assertEquals(department, departments.findById(department.id()).orElseThrow());
        assertTrue(departments.findAll().contains(department));
        Department renamed = new Department(department.id(), "Renamed department");
        assertTrue(departments.update(renamed));
        assertEquals(renamed, departments.findById(department.id()).orElseThrow());
        assertTrue(departments.deleteById(department.id()));
        assertTrue(departments.findById(department.id()).isEmpty());
        assertFalse(departments.deleteById(department.id()));
        assertFalse(departments.update(renamed));
    }

    @Test
    void sellerCrudMapsDatesDecimalsAndJoinedDepartments() throws SQLException {
        Department first = departments.insert(new Department(null, "First"));
        Department second = departments.insert(new Department(null, "Second"));
        Seller seller = sellers.insert(newSeller(first));
        assertTrue(seller.id() > 0);
        assertEquals(seller, sellers.findById(seller.id()).orElseThrow());
        assertTrue(sellers.findAll().contains(seller));
        assertEquals(seller, sellers.findByDepartment(first.id()).getFirst());
        Seller moved = new Seller(seller.id(), "Updated", seller.email(), LocalDate.of(2000, 2, 29),
                new BigDecimal("3456.78"), second);
        assertTrue(sellers.update(moved));
        assertEquals(moved, sellers.findById(seller.id()).orElseThrow());
        assertTrue(sellers.findByDepartment(first.id()).isEmpty());
        assertEquals(1, sellers.findByDepartment(second.id()).size());
        assertTrue(sellers.deleteById(seller.id()));
        assertFalse(sellers.deleteById(seller.id()));
        assertFalse(sellers.update(moved));
        assertTrue(sellers.findById(seller.id()).isEmpty());
    }

    @Test
    void parameterBindingTreatsSqlLookingInputAsDataAndForeignKeysRejectParentDeletion() throws SQLException {
        Department department = departments.insert(new Department(null, "O'Neil'); DROP TABLE seller; --"));
        assertEquals(department, departments.findById(department.id()).orElseThrow());
        Seller seller = sellers.insert(newSeller(department));
        SQLException failure = assertThrows(SQLException.class, () -> departments.deleteById(department.id()));
        assertTrue(failure.getSQLState().startsWith("23"));
        assertEquals(seller, sellers.findById(seller.id()).orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> departments.insert(department));
        assertThrows(IllegalArgumentException.class, () -> sellers.insert(seller));
        assertThrows(IllegalArgumentException.class, () -> departments.update(new Department(null, "No ID")));
        assertThrows(IllegalArgumentException.class, () -> sellers.update(newSeller(department)));
    }

    private static Seller newSeller(Department department) {
        return new Seller(null, "Test seller", UUID.randomUUID() + "@example.test",
                LocalDate.of(1995, 6, 15), new BigDecimal("1234.56"), department);
    }
}
