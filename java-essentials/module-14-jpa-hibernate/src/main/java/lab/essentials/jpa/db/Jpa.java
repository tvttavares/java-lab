package lab.essentials.jpa.db;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import java.util.Map;
import java.util.function.Function;

public final class Jpa {
    private Jpa() {
    }

    public static EntityManagerFactory openFactory() {
        return Persistence.createEntityManagerFactory("seller-lab", connectionProperties(System.getenv()));
    }

    public static Map<String, Object> connectionProperties(Map<String, String> environment) {
        String password = environment.get("JPA_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Set JPA_PASSWORD or run Import-JpaEnvironment.ps1");
        }
        return Map.of(
                "jakarta.persistence.jdbc.url", environment.getOrDefault("JPA_URL",
                        "jdbc:mysql://localhost:3308/jpa_lab?sslMode=DISABLED&allowPublicKeyRetrieval=true"),
                "jakarta.persistence.jdbc.user", environment.getOrDefault("JPA_USER", "jpa_student"),
                "jakarta.persistence.jdbc.password", password,
                "jakarta.persistence.jdbc.driver", "com.mysql.cj.jdbc.Driver");
    }

    /** One unit of work owns one EntityManager. Returned entities are detached after this method. */
    public static <T> T inTransaction(EntityManagerFactory factory, Function<EntityManager, T> work) {
        try (EntityManager entityManager = factory.createEntityManager()) {
            EntityTransaction transaction = entityManager.getTransaction();
            try {
                transaction.begin();
                T result = work.apply(entityManager);
                transaction.commit();
                return result;
            } catch (RuntimeException | Error failure) {
                try {
                    if (transaction.isActive()) {
                        transaction.rollback();
                    }
                } catch (RuntimeException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                throw failure;
            }
        }
    }
}
