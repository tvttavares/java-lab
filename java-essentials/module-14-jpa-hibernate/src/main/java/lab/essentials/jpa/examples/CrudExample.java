package lab.essentials.jpa.examples;

import jakarta.persistence.EntityManagerFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lab.essentials.jpa.db.Jpa;
import lab.essentials.jpa.model.Department;
import lab.essentials.jpa.model.Seller;
import lab.essentials.jpa.model.SellerProfile;
import lab.essentials.jpa.model.Skill;
import lab.essentials.jpa.repository.SellerRepository;

public final class CrudExample {
    private CrudExample() {
    }

    private record Created(long sellerId, long departmentId, long skillId) {
    }

    public static void main(String[] args) {
        // Build once per application, not once per query. All persistence contexts close before the factory.
        try (EntityManagerFactory factory = Jpa.openFactory()) {
            Created created = Jpa.inTransaction(factory, entityManager -> {
                Department department = new Department("JPA practice");
                Skill skill = new Skill("JPA " + UUID.randomUUID());
                entityManager.persist(department);
                entityManager.persist(skill);
                Seller seller = new Seller("New seller", UUID.randomUUID() + "@example.test",
                        LocalDate.of(1995, 5, 20), new BigDecimal("3000.00"), department);
                seller.setProfile(new SellerProfile("Learning entity relationships."));
                seller.addSkill(skill);
                new SellerRepository(entityManager).insert(seller);
                return new Created(seller.getId(), department.getId(), skill.getId());
            });
            try {
                Jpa.inTransaction(factory, entityManager -> {
                    Seller seller = new SellerRepository(entityManager).findWithRelationships(created.sellerId()).orElseThrow();
                    System.out.printf("Read: %s, department=%s, profile=%s, skills=%s%n", seller.getName(),
                            seller.getDepartment().getName(), seller.getProfile().getBiography(),
                            seller.getSkills().stream().map(Skill::getName).toList());
                    seller.rename("Updated seller");
                    seller.changeSalary(new BigDecimal("3500.00"));
                    // Managed changes are detected automatically; no UPDATE SQL or merge call is needed.
                    return null;
                });
                Jpa.inTransaction(factory, entityManager -> {
                    SellerRepository repository = new SellerRepository(entityManager);
                    Seller seller = repository.findById(created.sellerId()).orElseThrow();
                    System.out.printf("Updated: %s, salary=%s, version=%d%n",
                            seller.getName(), seller.getBaseSalary(), seller.getVersion());
                    System.out.println("Seller count: " + repository.findAll().size());
                    return null;
                });
            } finally {
                Jpa.inTransaction(factory, entityManager -> {
                    new SellerRepository(entityManager).deleteById(created.sellerId());
                    // Flush deletion of the seller, its private profile, and join rows before deleting shared parents.
                    entityManager.flush();
                    entityManager.remove(entityManager.find(Skill.class, created.skillId()));
                    entityManager.remove(entityManager.find(Department.class, created.departmentId()));
                    return null;
                });
            }
            System.out.println("Deleted practice data; seed data was preserved.");
        }
    }
}
