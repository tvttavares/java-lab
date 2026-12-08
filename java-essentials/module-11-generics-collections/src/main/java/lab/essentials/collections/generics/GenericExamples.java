package lab.essentials.collections.generics;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class GenericExamples {
    private GenericExamples() {
    }

    public static <T extends Comparable<? super T>> T max(T first, T second) {
        Objects.requireNonNull(first, "first");
        Objects.requireNonNull(second, "second");
        return first.compareTo(second) >= 0 ? first : second;
    }

    public static double sum(List<? extends Number> numbers) {
        double result = 0;
        for (Number number : numbers) {
            result += number.doubleValue();
        }
        return result;
    }

    public static void addDefaults(List<? super Integer> destination) {
        destination.add(1);
        destination.add(2);
    }

    public static int countElements(List<?> items) {
        return items.size();
    }

    public static <T> void copy(List<? extends T> source, List<? super T> destination) {
        for (T item : source) {
            destination.add(item);
        }
    }

    public static void main(String[] args) {
        Pair<String, Integer> pair = new Pair<>("apples", 3);
        System.out.println("Pair: " + pair + ", swapped: " + pair.swap());
        System.out.println("Maximum: " + max(3, 8));
        System.out.println("Sum: " + sum(List.of(1, 2, 3)));
        List<Number> numbers = new ArrayList<>();
        addDefaults(numbers);
        copy(List.of(4, 5), numbers);
        System.out.println("Destination: " + numbers + ", count: " + countElements(numbers));
    }
}
