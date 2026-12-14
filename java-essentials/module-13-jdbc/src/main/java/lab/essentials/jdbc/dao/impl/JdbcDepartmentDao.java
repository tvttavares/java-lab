package lab.essentials.jdbc.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lab.essentials.jdbc.dao.DepartmentDao;
import lab.essentials.jdbc.model.Department;

/** Closes statements and result sets, but never the injected connection. */
public final class JdbcDepartmentDao implements DepartmentDao {
    private final Connection connection;

    public JdbcDepartmentDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "connection");
    }

    @Override
    public Department insert(Department department) throws SQLException {
        if (department.id() != null) {
            throw new IllegalArgumentException("Insert requires a department without an ID");
        }
        String sql = "INSERT INTO department (name) VALUES (?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, department.name());
            return new Department(GeneratedKeys.insertAndGetId(statement), department.name());
        }
    }

    @Override
    public boolean update(Department department) throws SQLException {
        if (department.id() == null) {
            throw new IllegalArgumentException("Update requires a department ID");
        }
        try (PreparedStatement statement = connection.prepareStatement("UPDATE department SET name = ? WHERE id = ?")) {
            statement.setString(1, department.name());
            statement.setInt(2, department.id());
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public boolean deleteById(int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM department WHERE id = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public Optional<Department> findById(int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT id, name FROM department WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(mapRow(rows)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Department> findAll() throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT id, name FROM department ORDER BY id");
             ResultSet rows = statement.executeQuery()) {
            List<Department> departments = new ArrayList<>();
            while (rows.next()) {
                departments.add(mapRow(rows));
            }
            return departments;
        }
    }

    private static Department mapRow(ResultSet rows) throws SQLException {
        return new Department(rows.getInt("id"), rows.getString("name"));
    }
}
