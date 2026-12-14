package lab.essentials.jdbc.integration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;
import lab.essentials.jdbc.db.Database;
import lab.essentials.jdbc.examples.BatchExample;
import lab.essentials.jdbc.examples.CursorExample;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("mysql")
class JdbcApiIntegrationTest {
    @Test
    void scrollsOverMultipleRowsInBothDirections() throws Exception {
        try (Connection connection = Database.open();
             Statement statement = connection.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
             ResultSet rows = statement.executeQuery("""
                     SELECT 'Alpha' AS name, 1 AS position
                     UNION ALL SELECT 'Beta', 2
                     UNION ALL SELECT 'Gamma', 3
                     ORDER BY position
                     """)) {
            assertEquals(ResultSet.TYPE_SCROLL_INSENSITIVE, rows.getType());
            assertTrue(rows.isBeforeFirst());
            assertEquals(List.of("first: Alpha", "last: Gamma", "absolute(2): Beta", "relative(-1): Alpha",
                    "next row 1: Alpha", "next row 2: Beta", "next row 3: Gamma",
                    "previous: Gamma", "absolute(-1): Gamma"), CursorExample.navigate(rows));
            assertEquals(3, rows.getRow());
            rows.afterLast();
            assertTrue(rows.isAfterLast());
            assertFalse(rows.next());
        }
    }

    @Test
    void cursorExampleAlsoHandlesEmptyAndSingleRowResults() throws Exception {
        try (Connection connection = Database.open();
             Statement statement = connection.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY)) {
            try (ResultSet empty = statement.executeQuery("SELECT 'unused' AS name WHERE 1 = 0")) {
                assertTrue(CursorExample.navigate(empty).isEmpty());
            }
            try (ResultSet single = statement.executeQuery("SELECT 'Only' AS name")) {
                assertEquals(List.of("first: Only", "last: Only", "next row 1: Only",
                        "previous: Only", "absolute(-1): Only"), CursorExample.navigate(single));
            }
        }
    }

    @Test
    void batchCanBeRolledBackAndSqlNullRequiresWasNullForPrimitiveGetters() throws Exception {
        try (Connection connection = Database.open()) {
            connection.setAutoCommit(false);
            try {
                String name = "Batch test " + UUID.randomUUID();
                int[] counts = BatchExample.insertDepartments(connection, List.of(name, name));
                assertEquals(2, counts.length);
                for (int count : counts) {
                    assertTrue(count == 1 || count == Statement.SUCCESS_NO_INFO);
                }
                connection.rollback();
                try (PreparedStatement query = connection.prepareStatement("SELECT COUNT(*) FROM department WHERE name = ?")) {
                    query.setString(1, name);
                    try (ResultSet rows = query.executeQuery()) {
                        assertTrue(rows.next());
                        assertEquals(0, rows.getInt(1));
                    }
                }
                try (Statement query = connection.createStatement();
                     ResultSet rows = query.executeQuery("SELECT CAST(NULL AS SIGNED) AS nullable_number")) {
                    assertTrue(rows.next());
                    assertEquals(0, rows.getInt("nullable_number"));
                    assertTrue(rows.wasNull());
                }
            } finally {
                connection.rollback();
            }
        }
    }
}
