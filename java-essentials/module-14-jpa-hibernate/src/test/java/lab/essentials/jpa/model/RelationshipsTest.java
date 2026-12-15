package lab.essentials.jpa.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RelationshipsTest {
    @Test
    void movingSellerUpdatesBothDepartmentsWithoutDuplicates() {
        Department first = new Department("First");
        Department second = new Department("Second");
        Seller seller = seller(first);
        seller.moveTo(first);
        assertEquals(1, first.getSellers().size());
        seller.moveTo(second);
        assertTrue(first.getSellers().isEmpty());
        assertSame(seller, second.getSellers().getFirst());
        assertSame(second, seller.getDepartment());
        assertThrows(UnsupportedOperationException.class, () -> second.getSellers().clear());
    }

    @Test
    void skillMembershipIsBidirectionalAndDuplicateSafe() {
        Seller seller = seller(new Department("Department"));
        Skill skill = new Skill("Java");
        seller.addSkill(skill);
        seller.addSkill(skill);
        assertEquals(1, seller.getSkills().size());
        assertTrue(skill.getSellers().contains(seller));
        seller.removeSkill(skill);
        assertTrue(seller.getSkills().isEmpty());
        assertTrue(skill.getSellers().isEmpty());
    }

    @Test
    void profileCannotBeSharedAndRemovalClearsBothSides() {
        Seller first = seller(new Department("First"));
        Seller second = seller(new Department("Second"));
        SellerProfile profile = new SellerProfile("Biography");
        first.setProfile(profile);
        assertSame(first, profile.getSeller());
        assertThrows(IllegalArgumentException.class, () -> second.setProfile(profile));
        first.setProfile(null);
        assertNull(profile.getSeller());
        assertNull(first.getProfile());
    }

    @Test
    void invalidSalaryIsRejectedBeforePersistence() {
        Seller seller = seller(new Department("Department"));
        assertThrows(IllegalArgumentException.class, () -> seller.changeSalary(new BigDecimal("-0.01")));
        assertThrows(IllegalArgumentException.class, () -> seller.rename(" "));
    }

    private static Seller seller(Department department) {
        return new Seller("Seller", "seller@example.test", LocalDate.of(1990, 1, 1),
                new BigDecimal("1000.00"), department);
    }
}
