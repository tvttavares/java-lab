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
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FunctionalInterfacesExamplesTest {
    @Test
    void predicatesComposeAndShortCircuit() {
        Predicate<String> longName = value -> value.length() >= 4;
        Predicate<String> startsWithA = value -> value.startsWith("A");
        List<String> names = List.of("Ada", "Alice", "Bob");
        assertEquals(List.of("Alice"), FunctionalInterfacesExamples.select(names, longName.and(startsWithA)));
        assertEquals(List.of("Ada", "Alice"), FunctionalInterfacesExamples.select(names, longName.or(startsWithA)));
        assertEquals(List.of("Ada", "Bob"), FunctionalInterfacesExamples.select(names, longName.negate()));
        assertFalse(((Predicate<String>) value -> false).and(value -> {
            throw new AssertionError("and should short-circuit");
        }).test("ignored"));
        assertTrue(((Predicate<String>) value -> true).or(value -> {
            throw new AssertionError("or should short-circuit");
        }).test("ignored"));
    }

    @Test
    void consumersRunInOrderAndFunctionsComposeInTheDocumentedOrder() {
        List<String> calls = new ArrayList<>();
        Consumer<String> first = value -> calls.add("first " + value);
        Consumer<String> second = value -> calls.add("second " + value);
        FunctionalInterfacesExamples.visit(List.of("A", "B"), first.andThen(second));
        assertEquals(List.of("first A", "second A", "first B", "second B"), calls);
        Function<String, Integer> length = String::length;
        Function<Integer, Integer> twice = value -> value * 2;
        assertEquals(8, length.andThen(twice).apply("Java"));
        assertEquals(8, twice.compose(length).apply("Java"));
    }

    @Test
    void suppliersOperatorsBiFunctionsAndPrimitiveSpecializations() {
        Supplier<List<String>> factory = ArrayList::new;
        assertNotSame(factory.get(), factory.get());
        UnaryOperator<String> trim = String::trim;
        BinaryOperator<Integer> sum = Integer::sum;
        BiFunction<String, Integer, String> repeat = String::repeat;
        BiPredicate<String, String> equalIgnoringCase = String::equalsIgnoreCase;
        List<String> descriptions = new ArrayList<>();
        BiConsumer<String, Integer> describe = (name, count) -> descriptions.add(name + count);
        IntPredicate even = value -> value % 2 == 0;
        assertEquals("Java", trim.apply(" Java "));
        assertEquals(5, sum.apply(2, 3));
        assertEquals("aaa", repeat.apply("a", 3));
        assertTrue(equalIgnoringCase.test("JAVA", "java"));
        describe.accept("count=", 3);
        assertEquals(List.of("count=3"), descriptions);
        assertTrue(even.test(4));
        assertFalse(even.test(3));
    }
}
