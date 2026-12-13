package lab.essentials.functional.interfaces;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public final class FunctionalInterfacesExamples {
    private FunctionalInterfacesExamples() {
    }

    public static <T> List<T> select(List<T> values, Predicate<? super T> predicate) {
        List<T> result = new ArrayList<>();
        for (T value : values) {
            if (predicate.test(value)) {
                result.add(value);
            }
        }
        return result;
    }

    public static <T> void visit(List<T> values, Consumer<? super T> action) {
        for (T value : values) {
            action.accept(value);
        }
    }

    public static void main(String[] args) {
        Predicate<String> longName = name -> name.length() >= 4;
        Predicate<String> startsWithA = name -> name.startsWith("A");
        System.out.println("Combined predicates: " + select(List.of("Ada", "Alice", "Bob"),
                longName.and(startsWithA)));
        System.out.println("Negated predicate: " + select(List.of("Ada", "Alice"), longName.negate()));

        List<String> visited = new ArrayList<>();
        Consumer<String> record = visited::add;
        visit(List.of("Ada", "Bob"), record.andThen(name -> System.out.println("Visited " + name)));
        System.out.println("Recorded: " + visited);

        Function<String, Integer> length = String::length;
        Function<Integer, Integer> doubleValue = value -> value * 2;
        System.out.println("Composed functions: " + length.andThen(doubleValue).apply("Java"));
        Supplier<List<String>> newList = ArrayList::new;
        System.out.println("New list: " + newList.get());
        UnaryOperator<String> trim = String::trim;
        BiFunction<Integer, Integer, Integer> sum = Integer::sum;
        BiPredicate<String, String> sameIgnoringCase = String::equalsIgnoreCase;
        BiConsumer<String, Integer> describe = (name, count) -> System.out.println(name + ": " + count);
        BinaryOperator<Integer> maximum = Integer::max;
        IntPredicate even = number -> number % 2 == 0;
        System.out.println("Trimmed: '" + trim.apply(" Java ") + "'");
        System.out.println("Sum: " + sum.apply(2, 3));
        System.out.println("Equal ignoring case: " + sameIgnoringCase.test("JAVA", "java"));
        System.out.println("Even: " + even.test(4));
        describe.accept("Maximum", maximum.apply(4, 7));
    }
}
