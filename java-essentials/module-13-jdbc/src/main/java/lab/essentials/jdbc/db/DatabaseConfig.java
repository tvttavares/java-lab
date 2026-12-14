package lab.essentials.jdbc.db;

import java.util.Map;
import java.util.Objects;

/** Reads Java process environment variables; Docker Compose's .env is not loaded by Java. */
public record DatabaseConfig(String url, String user, String password) {
    public DatabaseConfig {
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(user, "user");
        Objects.requireNonNull(password, "password");
        if (!url.startsWith("jdbc:mysql://") || user.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("A MySQL JDBC URL, user, and nonblank password are required");
        }
    }

    public static DatabaseConfig fromEnvironment() {
        return fromEnvironment(System.getenv());
    }

    public static DatabaseConfig fromEnvironment(Map<String, String> environment) {
        String password = environment.get("JDBC_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Set JDBC_PASSWORD in the Java process environment");
        }
        return new DatabaseConfig(
                environment.getOrDefault("JDBC_URL",
                        "jdbc:mysql://localhost:3307/jdbc_lab?sslMode=DISABLED&allowPublicKeyRetrieval=true"),
                environment.getOrDefault("JDBC_USER", "jdbc_student"),
                password);
    }

    @Override
    public String toString() {
        return "DatabaseConfig[connection details redacted]";
    }
}
