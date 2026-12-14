package lab.essentials.jdbc.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lab.essentials.jdbc.dao.SellerDao;
import lab.essentials.jdbc.model.Department;
import lab.essentials.jdbc.model.Seller;

public final class JdbcSellerDao implements SellerDao {
    private static final String SELECT = """
            SELECT s.id, s.name, s.email, s.birth_date, s.base_salary,
                   d.id AS department_id, d.name AS department_name
            FROM seller s
            JOIN department d ON d.id = s.department_id
            """;

    private final Connection connection;

    public JdbcSellerDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "connection");
    }

    @Override
    public Seller insert(Seller seller) throws SQLException {
        if (seller.id() != null) {
            throw new IllegalArgumentException("Insert requires a seller without an ID");
        }
        String sql = """
                INSERT INTO seller (name, email, birth_date, base_salary, department_id)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindValues(statement, seller);
            int id = GeneratedKeys.insertAndGetId(statement);
            return new Seller(id, seller.name(), seller.email(), seller.birthDate(), seller.baseSalary(), seller.department());
        }
    }

    @Override
    public boolean update(Seller seller) throws SQLException {
        if (seller.id() == null) {
            throw new IllegalArgumentException("Update requires a seller ID");
        }
        String sql = """
                UPDATE seller SET name = ?, email = ?, birth_date = ?, base_salary = ?, department_id = ?
                WHERE id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bindValues(statement, seller);
            statement.setInt(6, seller.id());
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public boolean deleteById(int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM seller WHERE id = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public Optional<Seller> findById(int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE s.id = ?")) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(mapRow(rows)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Seller> findAll() throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY s.id");
             ResultSet rows = statement.executeQuery()) {
            return readAll(rows);
        }
    }

    @Override
    public List<Seller> findByDepartment(int departmentId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE d.id = ? ORDER BY s.id")) {
            statement.setInt(1, departmentId);
            try (ResultSet rows = statement.executeQuery()) {
                return readAll(rows);
            }
        }
    }

    private static void bindValues(PreparedStatement statement, Seller seller) throws SQLException {
        if (seller.department().id() == null) {
            throw new IllegalArgumentException("Seller must reference an inserted department");
        }
        statement.setString(1, seller.name());
        statement.setString(2, seller.email());
        statement.setObject(3, seller.birthDate());
        statement.setBigDecimal(4, seller.baseSalary());
        statement.setInt(5, seller.department().id());
    }

    private static Seller mapRow(ResultSet rows) throws SQLException {
        Department department = new Department(rows.getInt("department_id"), rows.getString("department_name"));
        return new Seller(rows.getInt("id"), rows.getString("name"), rows.getString("email"),
                rows.getObject("birth_date", LocalDate.class), rows.getBigDecimal("base_salary"), department);
    }

    private static List<Seller> readAll(ResultSet rows) throws SQLException {
        List<Seller> sellers = new ArrayList<>();
        while (rows.next()) {
            sellers.add(mapRow(rows));
        }
        return sellers;
    }
}
