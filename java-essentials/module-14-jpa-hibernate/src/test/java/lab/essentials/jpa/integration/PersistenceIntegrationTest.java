package lab.essentials.jpa.integration;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PersistenceException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lab.essentials.jpa.db.Jpa;
import lab.essentials.jpa.model.Department;
import lab.essentials.jpa.model.Seller;
import lab.essentials.jpa.model.SellerProfile;
import lab.essentials.jpa.model.Skill;
import lab.essentials.jpa.repository.SellerRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("mysql")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PersistenceIntegrationTest {
    private EntityManagerFactory factory;
    private Fixture fixture;

    private record Fixture(long firstSeller, long secondSeller, long firstDepartment,
                           long secondDepartment, long skill, long profile) {
    }

    @BeforeAll
    void openFactory() {
        factory = Jpa.openFactory();
    }

    @AfterAll
    void closeFactory() {
        if (factory != null) {
            factory.close();
        }
    }

    @BeforeEach
    void createCommittedFixture() {
        fixture = Jpa.inTransaction(factory, em -> {
            Department first = new Department("Integration first");
            Department second = new Department("Integration second");
            Skill skill = new Skill("Integration " + UUID.randomUUID());
            em.persist(first);
            em.persist(second);
            em.persist(skill);
            Seller seller = newSeller(first);
            seller.setProfile(new SellerProfile("Integration biography"));
            seller.addSkill(skill);
            Seller other = newSeller(first);
            other.addSkill(skill);
            em.persist(seller);
            em.persist(other);
            em.flush();
            return new Fixture(seller.getId(), other.getId(), first.getId(), second.getId(),
                    skill.getId(), seller.getProfile().getId());
        });
    }

    @AfterEach
    void removeOnlyFixtureData() {
        if (fixture != null) {
            Jpa.inTransaction(factory, em -> {
                SellerRepository repository = new SellerRepository(em);
                repository.deleteById(fixture.firstSeller());
                repository.deleteById(fixture.secondSeller());
                em.flush();
                em.remove(em.find(Skill.class, fixture.skill()));
                em.remove(em.find(Department.class, fixture.firstDepartment()));
                em.remove(em.find(Department.class, fixture.secondDepartment()));
                return null;
            });
            fixture = null;
        }
    }

    @Test
    void readsAllMappingsThroughAFetchJoinAndPersistenceContextIdentity() {
        Seller detached = Jpa.inTransaction(factory, em -> {
            SellerRepository repository = new SellerRepository(em);
            Seller seller = repository.findWithRelationships(fixture.firstSeller()).orElseThrow();
            assertTrue(seller.getId() > 0);
            assertTrue(em.contains(seller));
            assertTrue(repository.findById(seller.getId()).orElseThrow() == seller);
            assertEquals(LocalDate.of(1995, 6, 15), seller.getBirthDate());
            assertEquals(new BigDecimal("1234.56"), seller.getBaseSalary());
            assertEquals(fixture.firstDepartment(), seller.getDepartment().getId());
            assertEquals(2, seller.getDepartment().getSellers().size());
            assertEquals(fixture.profile(), seller.getProfile().getId());
            assertEquals(fixture.skill(), seller.getSkills().iterator().next().getId());
            assertTrue(repository.findAll().stream().anyMatch(value -> value.getId().equals(seller.getId())));
            assertTrue(repository.findById(Long.MAX_VALUE).isEmpty());
            assertTrue(repository.findWithRelationships(Long.MAX_VALUE).isEmpty());
            return seller;
        });
        assertEquals("Integration biography", detached.getProfile().getBiography());
        assertEquals(1, detached.getSkills().size());
    }

    @Test
    void dirtyCheckingUpdatesScalarValuesAndOwningForeignKey() {
        Jpa.inTransaction(factory, em -> {
            Seller seller = em.find(Seller.class, fixture.firstSeller());
            seller.rename("Updated name");
            seller.changeSalary(new BigDecimal("2345.67"));
            seller.moveTo(em.find(Department.class, fixture.secondDepartment()));
            return null;
        });
        Jpa.inTransaction(factory, em -> {
            Seller seller = em.find(Seller.class, fixture.firstSeller());
            assertEquals("Updated name", seller.getName());
            assertEquals(new BigDecimal("2345.67"), seller.getBaseSalary());
            assertEquals(fixture.secondDepartment(), seller.getDepartment().getId());
            assertEquals(1, seller.getVersion());
            assertEquals(1, em.find(Department.class, fixture.firstDepartment()).getSellers().size());
            return null;
        });
    }

    @Test
    void removingSkillAndProfileDeletesOnlyOwnedRows() {
        Jpa.inTransaction(factory, em -> {
            Seller seller = em.find(Seller.class, fixture.firstSeller());
            seller.removeSkill(em.find(Skill.class, fixture.skill()));
            seller.setProfile(null);
            return null;
        });
        Jpa.inTransaction(factory, em -> {
            assertNull(em.find(SellerProfile.class, fixture.profile()));
            assertTrue(em.find(Seller.class, fixture.firstSeller()).getSkills().isEmpty());
            Skill skill = em.find(Skill.class, fixture.skill());
            assertEquals(1, skill.getSellers().size());
            assertEquals(fixture.secondSeller(), skill.getSellers().iterator().next().getId());
            return null;
        });
    }

    @Test
    void deletingSellerCascadesProfileButPreservesSharedSkillAndDepartment() {
        Jpa.inTransaction(factory, em -> {
            assertTrue(new SellerRepository(em).deleteById(fixture.firstSeller()));
            return null;
        });
        Jpa.inTransaction(factory, em -> {
            SellerRepository repository = new SellerRepository(em);
            assertFalse(repository.deleteById(fixture.firstSeller()));
            assertNull(em.find(SellerProfile.class, fixture.profile()));
            assertEquals(1, em.find(Skill.class, fixture.skill()).getSellers().size());
            assertEquals(1, em.find(Department.class, fixture.firstDepartment()).getSellers().size());
            return null;
        });
    }

    @Test
    void mergeCopiesDetachedStateRatherThanReattachingTheArgument() {
        Seller detached = Jpa.inTransaction(factory,
                em -> new SellerRepository(em).findWithRelationships(fixture.firstSeller()).orElseThrow());
        detached.rename("Detached change");
        Jpa.inTransaction(factory, em -> {
            assertFalse(em.contains(detached));
            Seller managed = new SellerRepository(em).merge(detached);
            assertNotSame(detached, managed);
            assertTrue(em.contains(managed));
            return null;
        });
        Jpa.inTransaction(factory, em -> {
            assertEquals("Detached change", em.find(Seller.class, fixture.firstSeller()).getName());
            return null;
        });
    }

    @Test
    void failedInsertAndRuntimeFailureRollBackTheEntireUnitOfWork() {
        String departmentName = "Rolled back " + UUID.randomUUID();
        assertThrows(PersistenceException.class, () -> Jpa.inTransaction(factory, em -> {
            String duplicateEmail = em.find(Seller.class, fixture.firstSeller()).getEmail();
            Department department = new Department(departmentName);
            em.persist(department);
            em.persist(new Seller("Duplicate", duplicateEmail, LocalDate.of(1990, 1, 1),
                    new BigDecimal("1000.00"), department));
            return null;
        }));
        assertThrows(IllegalStateException.class, () -> Jpa.inTransaction(factory, em -> {
            em.find(Seller.class, fixture.firstSeller()).rename("Must not survive");
            em.flush();
            throw new IllegalStateException("Intentional runtime failure");
        }));
        Jpa.inTransaction(factory, em -> {
            assertEquals(List.of(), em.createQuery("select d from Department d where d.name = :name", Department.class)
                    .setParameter("name", departmentName).getResultList());
            assertEquals("Test seller", em.find(Seller.class, fixture.firstSeller()).getName());
            return null;
        });
    }

    @Test
    void versionRejectsAStaleConcurrentUpdate() {
        try (EntityManager first = factory.createEntityManager();
             EntityManager second = factory.createEntityManager()) {
            first.getTransaction().begin();
            second.getTransaction().begin();
            try {
                Seller firstCopy = first.find(Seller.class, fixture.firstSeller());
                Seller secondCopy = second.find(Seller.class, fixture.firstSeller());
                firstCopy.rename("First writer");
                first.getTransaction().commit();
                secondCopy.rename("Stale writer");
                assertThrows(OptimisticLockException.class, second::flush);
            } finally {
                if (first.getTransaction().isActive()) {
                    first.getTransaction().rollback();
                }
                if (second.getTransaction().isActive()) {
                    second.getTransaction().rollback();
                }
            }
        }
        Jpa.inTransaction(factory, em -> {
            assertEquals("First writer", em.find(Seller.class, fixture.firstSeller()).getName());
            return null;
        });
    }

    private static Seller newSeller(Department department) {
        return new Seller("Test seller", UUID.randomUUID() + "@example.test", LocalDate.of(1995, 6, 15),
                new BigDecimal("1234.56"), department);
    }
}
