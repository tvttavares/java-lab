package lab.essentials.jdbc.dao.impl;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

final class GeneratedKeys {
    private GeneratedKeys() {
    }

    static int insertAndGetId(PreparedStatement statement) throws SQLException {
        if (statement.executeUpdate() != 1) {
            throw new SQLException("Expected exactly one inserted row");
        }
        try (ResultSet keys = statement.getGeneratedKeys()) {
            if (!keys.next()) {
                throw new SQLException("Insert did not return a generated key");
            }
            return keys.getInt(1);
        }
    }
}
