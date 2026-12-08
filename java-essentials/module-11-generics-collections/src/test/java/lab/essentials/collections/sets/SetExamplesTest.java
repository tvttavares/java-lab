package lab.essentials.collections.sets;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SetExamplesTest {
    @Test
    void setsRemoveDuplicatesAndOfferDifferentOrderingPolicies() {
        Set<String> insertionOrder = new LinkedHashSet<>(List.of("pear", "apple", "pear"));
        assertEquals(List.of("pear", "apple"), new ArrayList<>(insertionOrder));
        assertFalse(insertionOrder.add("apple"));
        assertEquals(List.of("apple", "pear"), new ArrayList<>(new TreeSet<>(insertionOrder)));
        assertEquals(Set.of("pear", "apple"), new HashSet<>(insertionOrder));
    }

    @Test
    void setOperationsDoNotMutateInputs() {
        Set<String> left = new LinkedHashSet<>(List.of("a", "b"));
        Set<String> right = new LinkedHashSet<>(List.of("b", "c"));
        assertEquals(Set.of("a", "b", "c"), SetExamples.union(left, right));
        assertEquals(Set.of("b"), SetExamples.intersection(left, right));
        assertEquals(Set.of("a"), SetExamples.difference(left, right));
        assertEquals(List.of("a", "b"), new ArrayList<>(left));
        assertEquals(List.of("b", "c"), new ArrayList<>(right));
    }

    @Test
    void sortedSetUsesComparatorForUniqueness() {
        Set<String> words = new TreeSet<>(Comparator.comparingInt(String::length));
        assertTrue(words.add("cat"));
        assertFalse(words.add("dog"));
        assertEquals(1, words.size());
    }
}
