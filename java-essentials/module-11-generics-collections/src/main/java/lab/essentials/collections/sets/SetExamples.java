package lab.essentials.collections.sets;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.TreeSet;

public final class SetExamples {
    private SetExamples() {
    }

    public static Set<String> union(Collection<String> left, Collection<String> right) {
        Set<String> result = new LinkedHashSet<>(left);
        result.addAll(right);
        return result;
    }

    public static Set<String> intersection(Collection<String> left, Collection<String> right) {
        Set<String> result = new LinkedHashSet<>(left);
        result.retainAll(right);
        return result;
    }

    public static Set<String> difference(Collection<String> left, Collection<String> right) {
        Set<String> result = new LinkedHashSet<>(left);
        result.removeAll(right);
        return result;
    }

    public static void main(String[] args) {
        Set<String> hash = new HashSet<>(Set.of("pear", "apple", "orange"));
        Set<String> insertionOrder = new LinkedHashSet<>();
        insertionOrder.add("pear");
        insertionOrder.add("apple");
        insertionOrder.add("pear");
        Set<String> sorted = new TreeSet<>(insertionOrder);
        System.out.println("HashSet contains apple: " + hash.contains("apple"));
        System.out.println("Insertion order: " + insertionOrder);
        System.out.println("Sorted: " + sorted);
        System.out.println("Union: " + union(insertionOrder, Set.of("orange")));
        System.out.println("Intersection: " + intersection(insertionOrder, Set.of("apple")));
        System.out.println("Difference: " + difference(insertionOrder, Set.of("apple")));
    }
}
