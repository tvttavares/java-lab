package lab.essentials.jdbc.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import lab.essentials.jdbc.model.Seller;

public interface SellerDao {
    Seller insert(Seller seller) throws SQLException;

    boolean update(Seller seller) throws SQLException;

    boolean deleteById(int id) throws SQLException;

    Optional<Seller> findById(int id) throws SQLException;

    List<Seller> findAll() throws SQLException;

    List<Seller> findByDepartment(int departmentId) throws SQLException;
}
