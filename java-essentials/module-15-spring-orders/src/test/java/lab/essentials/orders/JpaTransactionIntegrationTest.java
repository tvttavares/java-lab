package lab.essentials.orders;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.OptimisticLockException;
import java.time.Instant;
import lab.essentials.orders.domain.Category;
import lab.essentials.orders.domain.Customer;
import lab.essentials.orders.domain.OrderStatus;
import lab.essentials.orders.domain.PurchaseOrder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {"lab.seed.enabled=false", "spring.datasource.url=jdbc:h2:mem:orders-transaction-test;DB_CLOSE_DELAY=-1"})
class JpaTransactionIntegrationTest {
    @Autowired EntityManagerFactory factory;
    @Autowired TransactionTemplate transactions;

    @Test
    void flushedInsertIsRolledBackWhenBusinessOperationFails() {
        String category = "Rollback example";
        assertThrows(IllegalStateException.class, () -> transactions.executeWithoutResult(status -> {
            EntityManager entityManager = org.springframework.orm.jpa.EntityManagerFactoryUtils
                    .getTransactionalEntityManager(factory);
            assertNotNull(entityManager);
            entityManager.persist(new Category(category));
            entityManager.flush();
            throw new IllegalStateException("Intentional failure after flush");
        }));
        transactions.executeWithoutResult(status -> {
            EntityManager entityManager = org.springframework.orm.jpa.EntityManagerFactoryUtils
                    .getTransactionalEntityManager(factory);
            assertNotNull(entityManager);
            assertTrue(entityManager.createQuery("select c from Category c where c.name = :name", Category.class)
                    .setParameter("name", category).getResultList().isEmpty());
        });
    }

    @Test
    void orderVersionPreventsStaleConcurrentUpdates() {
        Long orderId = transactions.execute(status -> {
            EntityManager entityManager = org.springframework.orm.jpa.EntityManagerFactoryUtils
                    .getTransactionalEntityManager(factory);
            assertNotNull(entityManager);
            Customer customer = new Customer("Concurrent", "concurrent@example.test", "555-0101");
            entityManager.persist(customer);
            PurchaseOrder order = new PurchaseOrder(Instant.parse("2025-01-01T00:00:00Z"),
                    OrderStatus.WAITING_PAYMENT, customer);
            entityManager.persist(order);
            entityManager.flush();
            return order.getId();
        });
        assertNotNull(orderId);
        try (EntityManager first = factory.createEntityManager(); EntityManager second = factory.createEntityManager()) {
            first.getTransaction().begin();
            second.getTransaction().begin();
            try {
                PurchaseOrder firstCopy = first.find(PurchaseOrder.class, orderId);
                PurchaseOrder secondCopy = second.find(PurchaseOrder.class, orderId);
                firstCopy.changeStatus(OrderStatus.CANCELED);
                first.getTransaction().commit();
                secondCopy.changeStatus(OrderStatus.PAID);
                assertThrows(OptimisticLockException.class, second::flush);
            } finally {
                if (first.getTransaction().isActive()) first.getTransaction().rollback();
                if (second.getTransaction().isActive()) second.getTransaction().rollback();
            }
        }
        transactions.executeWithoutResult(status -> {
            EntityManager entityManager = org.springframework.orm.jpa.EntityManagerFactoryUtils
                    .getTransactionalEntityManager(factory);
            assertNotNull(entityManager);
            assertEquals(OrderStatus.CANCELED, entityManager.find(PurchaseOrder.class, orderId).getStatus());
        });
    }
}
