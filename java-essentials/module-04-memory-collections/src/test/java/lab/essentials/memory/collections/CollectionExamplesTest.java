package lab.essentials.memory.collections;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class CollectionExamplesTest {
    @Test
    void modifiesArrayListAndSearchesByValue() {
        List<String> names = CollectionExamples.activeNames();

        assertInstanceOf(java.util.ArrayList.class, names);
        assertEquals(List.of("Grace", "Barbara"), names);
        assertEquals(true, names.contains("Grace"));
        assertEquals(0, names.indexOf("Grace"));
    }

    @Test
    void demonstratesLinkedListOperationsWithoutAssumingItIsAlwaysFaster() {
        List<String> names = CollectionExamples.linkedNames();

        assertInstanceOf(java.util.LinkedList.class, names);
        assertEquals(List.of("Ada", "Grace", "Alan"), names);
        assertEquals("Ada", names.get(0));
    }
}
