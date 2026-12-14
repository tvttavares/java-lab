package lab.essentials.jdbc.dao;

import java.sql.Connection;
import java.util.Objects;
import lab.essentials.jdbc.dao.impl.JdbcDepartmentDao;
import lab.essentials.jdbc.dao.impl.JdbcSellerDao;

/** Wires JDBC implementations without opening hidden connections or introducing a framework. */
public final class DaoFactory {
    private final Connection connection;

    public DaoFactory(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "connection");
    }

    public DepartmentDao createDepartmentDao() {
        return new JdbcDepartmentDao(connection);
    }

    public SellerDao createSellerDao() {
        return new JdbcSellerDao(connection);
    }
}
