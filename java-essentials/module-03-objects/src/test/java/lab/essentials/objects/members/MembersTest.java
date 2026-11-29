package lab.essentials.objects.members;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MembersTest {
    @Test
    void staticStateIsSharedAndInstanceStateIsSeparate() {
        int before = StaticMembersExamples.getInstancesCreated();
        StaticMembersExamples first = new StaticMembersExamples();
        StaticMembersExamples second = new StaticMembersExamples();

        assertEquals(before + 1, first.getInstanceNumber());
        assertEquals(before + 2, second.getInstanceNumber());
        assertEquals(before + 2, StaticMembersExamples.getInstancesCreated());
        assertEquals(3, StaticMembersExamples.MAX_ATTEMPTS);
    }

    @Test
    void publicOperationControlsAccessToPrivateState() {
        AccessLevels values = new AccessLevels();

        assertEquals("public", values.publicValue);
        assertEquals("protected", values.protectedValue);
        assertEquals("package-private", values.packagePrivateValue);
        assertEquals("private", values.getPrivateValue());

        values.clearPrivateValueThroughPublicOperation();
        assertEquals("", values.getPrivateValue());
    }
}
