package lab.essentials.jdbc.db;

import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseConfigTest {
    @Test
    void requiresAnExplicitPasswordAndProvidesLocalConnectionDefaults() {
        assertThrows(IllegalArgumentException.class, () -> DatabaseConfig.fromEnvironment(Map.of()));
        assertThrows(IllegalArgumentException.class, () -> DatabaseConfig.fromEnvironment(Map.of("JDBC_PASSWORD", " ")));
        DatabaseConfig config = DatabaseConfig.fromEnvironment(Map.of("JDBC_PASSWORD", "test-only"));
        assertTrue(config.url().startsWith("jdbc:mysql://localhost:3307/jdbc_lab"));
        assertEquals("jdbc_student", config.user());
        assertFalse(config.toString().contains("test-only"));
    }

    @Test
    void acceptsOverridesAndRejectsAnUnrelatedDriverUrl() {
        DatabaseConfig config = DatabaseConfig.fromEnvironment(Map.of(
                "JDBC_URL", "jdbc:mysql://localhost:3310/another_lab",
                "JDBC_USER", "another_user", "JDBC_PASSWORD", "test-only"));
        assertEquals("jdbc:mysql://localhost:3310/another_lab", config.url());
        assertEquals("another_user", config.user());
        assertThrows(IllegalArgumentException.class,
                () -> new DatabaseConfig("jdbc:other:database", "user", "test-only"));
    }
}
