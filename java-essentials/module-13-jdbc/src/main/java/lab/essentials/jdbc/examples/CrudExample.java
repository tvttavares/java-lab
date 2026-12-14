package lab.essentials.jdbc.examples;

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

public final class CrudExample {
    private CrudExample() {
    }

    public static void main(String[] args) throws SQLException {
        try (Connection connection = Database.open()) {
            DaoFactory factory = new DaoFactory(connection);
            DepartmentDao departments = factory.createDepartmentDao();
            SellerDao sellers = factory.createSellerDao();
            Department department = departments.insert(new Department(null, "CRUD practice"));
            Seller seller = sellers.insert(new Seller(null, "New seller", UUID.randomUUID() + "@example.test",
                    LocalDate.of(1995, 5, 20), new BigDecimal("3000.00"), department));
            System.out.println("Generated seller ID: " + seller.id());
            System.out.println("Read: " + sellers.findById(seller.id()).orElseThrow());
            System.out.println("All departments: " + departments.findAll());
            System.out.println("All sellers: " + sellers.findAll());
            Seller updated = new Seller(seller.id(), "Updated seller", seller.email(), seller.birthDate(),
                    new BigDecimal("3500.00"), department);
            System.out.println("Updated: " + sellers.update(updated));
            System.out.println("By department: " + sellers.findByDepartment(department.id()));
            System.out.println("Renamed department: " + departments.update(new Department(department.id(), "Renamed practice")));
            System.out.println("Department: " + departments.findById(department.id()).orElseThrow());

            // Delete the child before its parent: the foreign key deliberately forbids the reverse order.
            System.out.println("Deleted seller: " + sellers.deleteById(seller.id()));
            System.out.println("Deleted department: " + departments.deleteById(department.id()));
            System.out.println("Seller absent: " + sellers.findById(seller.id()).isEmpty());
        }
    }
}
