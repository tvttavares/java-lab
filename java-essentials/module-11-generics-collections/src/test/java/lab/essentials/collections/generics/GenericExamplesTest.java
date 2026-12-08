package lab.essentials.collections.generics;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GenericExamplesTest {
    @Test
    void pairsAndBoundedMethodsWorkWithDifferentTypes() {
        assertEquals(new Pair<>(3, "apples"), new Pair<>("apples", 3).swap());
        assertEquals("pear", GenericExamples.max("apple", "pear"));
        assertEquals(6.5, GenericExamples.sum(List.of(1, 2.5, 3)));
        assertEquals(0.0, GenericExamples.sum(List.of()));
        assertThrows(NullPointerException.class, () -> GenericExamples.max(null, 2));
    }

    @Test
    void producerConsumerAndUnboundedWildcardAcceptDifferentTypes() {
        List<Number> destination = new ArrayList<>();
        GenericExamples.addDefaults(destination);
        GenericExamples.copy(List.of(3, 4), destination);
        assertEquals(List.of(1, 2, 3, 4), destination);
        assertEquals(2, GenericExamples.countElements(List.of("a", "b")));
        List<Object> objects = new ArrayList<>();
        GenericExamples.copy(List.of("x", "y"), objects);
        assertEquals(List.of("x", "y"), objects);
    }
}
