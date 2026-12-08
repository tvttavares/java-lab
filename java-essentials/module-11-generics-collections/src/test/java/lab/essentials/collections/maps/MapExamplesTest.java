package lab.essentials.collections.maps;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MapExamplesTest {
    @Test
    void countsWordsAndPreservesEncounterOrder() {
        Map<String, Integer> counts = MapExamples.countWords(List.of("b", "a", "b"));
        assertEquals(Map.of("a", 1, "b", 2), counts);
        assertEquals(List.of("b", "a"), List.copyOf(counts.keySet()));
        assertEquals(List.of("a", "b"), List.copyOf(new TreeMap<>(counts).keySet()));
        assertEquals(Map.of(), MapExamples.countWords(List.of()));
    }

    @Test
    void mapDistinguishesMissingKeysFromNullValuesAndViewsAreBacked() {
        Map<String, String> map = new HashMap<>();
        map.put("present", null);
        assertNull(map.get("present"));
        assertNull(map.get("missing"));
        assertTrue(map.containsKey("present"));
        assertFalse(map.containsKey("missing"));
        assertNull(map.getOrDefault("present", "default"));
        assertEquals("default", map.getOrDefault("missing", "default"));
        map.keySet().remove("present");
        assertTrue(map.isEmpty());
    }

    @Test
    void putReplacesValuesAndMergeAddsToExistingValue() {
        Map<String, Integer> map = new HashMap<>();
        assertNull(map.put("a", 1));
        assertEquals(1, map.put("a", 3));
        map.merge("a", 2, Integer::sum);
        assertEquals(5, map.get("a"));
        assertEquals(1, map.size());
    }
}
