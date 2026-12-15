package lab.essentials.jpa.db;

import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JpaConfigTest {
    @Test
    void requiresPasswordAndUsesSeparateJpaLabDefaults() {
        assertThrows(IllegalArgumentException.class, () -> Jpa.connectionProperties(Map.of()));
        assertThrows(IllegalArgumentException.class, () -> Jpa.connectionProperties(Map.of("JPA_PASSWORD", " ")));
        Map<String, Object> properties = Jpa.connectionProperties(Map.of("JPA_PASSWORD", "test-only"));
        assertEquals("jpa_student", properties.get("jakarta.persistence.jdbc.user"));
        assertEquals("jdbc:mysql://localhost:3308/jpa_lab?sslMode=DISABLED&allowPublicKeyRetrieval=true",
                properties.get("jakarta.persistence.jdbc.url"));
    }

    @Test
    void acceptsExplicitConnectionOverrides() {
        Map<String, Object> properties = Jpa.connectionProperties(Map.of(
                "JPA_PASSWORD", "test-only", "JPA_USER", "custom", "JPA_URL", "jdbc:mysql://localhost:3318/custom"));
        assertEquals("custom", properties.get("jakarta.persistence.jdbc.user"));
        assertEquals("jdbc:mysql://localhost:3318/custom", properties.get("jakarta.persistence.jdbc.url"));
    }
}
