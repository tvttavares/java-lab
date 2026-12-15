package lab.essentials.jpa.examples;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lab.essentials.jpa.db.Jpa;
import lab.essentials.jpa.model.Department;
import lab.essentials.jpa.model.Seller;

public final class EntityStateExample {
    private EntityStateExample() {
    }

    public static void main(String[] args) {
        try (EntityManagerFactory factory = Jpa.openFactory();
             EntityManager entityManager = factory.createEntityManager()) {
            EntityTransaction transaction = entityManager.getTransaction();
            transaction.begin();
            try {
                Department department = new Department("Temporary entity-state example");
                entityManager.persist(department);
                Seller seller = new Seller("Transient seller", UUID.randomUUID() + "@example.test",
                        LocalDate.of(1990, 1, 1), new BigDecimal("1000.00"), department);
                System.out.println("Transient; managed: " + entityManager.contains(seller));
                entityManager.persist(seller);
                System.out.println("After persist; managed: " + entityManager.contains(seller));
                seller.rename("Dirty checking update");
                entityManager.flush();
                entityManager.detach(seller);
                System.out.println("After detach; managed: " + entityManager.contains(seller));
                seller.rename("Detached modification");
                Seller managedCopy = entityManager.merge(seller);
                System.out.println("Merge result is the original instance: " + (managedCopy == seller));
                System.out.println("Merge result is managed: " + entityManager.contains(managedCopy));
                entityManager.remove(managedCopy);
                entityManager.flush();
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
            if (transaction.isActive()) {
                transaction.rollback();
            }
            System.out.println("Rolled back all example changes. Flush did not commit them.");
        }
    }
}
