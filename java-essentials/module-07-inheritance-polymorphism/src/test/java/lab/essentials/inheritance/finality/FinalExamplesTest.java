package lab.essentials.inheritance.finality;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FinalExamplesTest {
    @Test
    void finalReferenceDoesNotMakeItsObjectImmutable() {
        FinalExamples example = new FinalExamples("initial");
        example.addNote("added");

        assertEquals(List.of("initial", "added"), example.notes());
        assertThrows(UnsupportedOperationException.class, () -> example.notes().add("outside"));
    }
}
