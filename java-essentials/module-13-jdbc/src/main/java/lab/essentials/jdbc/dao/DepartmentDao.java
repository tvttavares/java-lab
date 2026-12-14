package lab.essentials.jdbc.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import lab.essentials.jdbc.model.Department;

/** CRUD contract. Implementations leave connection and transaction ownership with the caller. */
public interface DepartmentDao {
    Department insert(Department department) throws SQLException;

    boolean update(Department department) throws SQLException;

    boolean deleteById(int id) throws SQLException;

    Optional<Department> findById(int id) throws SQLException;

    List<Department> findAll() throws SQLException;
}
