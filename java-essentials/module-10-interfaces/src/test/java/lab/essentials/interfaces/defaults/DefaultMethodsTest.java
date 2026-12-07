package lab.essentials.interfaces.defaults;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DefaultMethodsTest {
    @Test
    void explicitOverrideResolvesConflictingDefaultsThroughBothInterfaceReferences() {
        Document document = new Document("report");
        Printable printable = document;
        Shareable shareable = document;
        assertEquals("Printable: report / Shareable item", printable.describe());
        assertEquals(printable.describe(), shareable.describe());
    }

    @Test
    void moreSpecificInterfaceAndClassMethodsTakePrecedence() {
        assertEquals("Detailed: report", new DefaultMethodsExample.DetailedDocument().describe());
        assertEquals("Class implementation", new DefaultMethodsExample.NamedDocument().describe());
        assertEquals("documents", Printable.category());
    }
}
