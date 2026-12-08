package lab.essentials.collections.maps;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class MapExamples {
    private MapExamples() {
    }

    public static Map<String, Integer> countWords(List<String> words) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String word : words) {
            counts.merge(word, 1, Integer::sum);
        }
        return counts;
    }

    public static void main(String[] args) {
        Map<String, Integer> counts = countWords(List.of("java", "sets", "java", "maps"));
        System.out.println("Counts in encounter order: " + counts);
        System.out.println("Sorted by key: " + new TreeMap<>(counts));
        System.out.println("Missing key default: " + counts.getOrDefault("other", 0));
        Map<String, String> nullable = new HashMap<>();
        nullable.put("known", null);
        System.out.println("Present null: " + nullable.containsKey("known"));
        System.out.println("Missing: " + nullable.containsKey("missing"));
        counts.forEach((word, count) -> System.out.println(word + " -> " + count));
    }
}
