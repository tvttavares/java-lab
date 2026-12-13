package lab.essentials.functional.streams;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StreamExamplesTest {
    @Test
    void streamsAndLoopsProduceTheSameSortedResultsIncludingBoundaries() {
        List<Product> products = StreamExamples.sampleProducts();
        assertEquals(List.of("Keyboard", "Monitor", "Mouse"), StreamExamples.expensiveNamesWithStreams(products, 2500));
        for (int threshold : List.of(0, 2500, 15001)) {
            assertEquals(StreamExamples.expensiveNamesWithLoops(products, threshold),
                    StreamExamples.expensiveNamesWithStreams(products, threshold));
        }
        assertEquals(List.of(), StreamExamples.expensiveNamesWithStreams(List.of(), 0));
        assertEquals(4, products.size());
    }

    @Test
    void groupingPreservesCategoryAndProductEncounterOrder() {
        Map<String, List<String>> grouped = StreamExamples.namesByCategory(StreamExamples.sampleProducts());
        assertEquals(List.of("Accessories", "Displays"), List.copyOf(grouped.keySet()));
        assertEquals(List.of("Keyboard", "Mouse", "Cable"), grouped.get("Accessories"));
        assertEquals(List.of("Monitor"), grouped.get("Displays"));
        assertTrue(StreamExamples.namesByCategory(List.of()).isEmpty());
    }

    @Test
    void flatMapDistinctAndSortedWorkTogether() {
        assertEquals(List.of("java", "lambdas", "streams"),
                StreamExamples.uniqueWords(List.of(List.of("java", "streams"), List.of(), List.of("java", "lambdas"))));
        assertEquals(List.of(), StreamExamples.uniqueWords(List.of()));
    }

    @Test
    void reductionsOptionalsAndPartitionsHandleEmptyInputs() {
        List<Product> products = StreamExamples.sampleProducts();
        assertEquals(23500, StreamExamples.totalPriceInCents(products));
        assertEquals("Cable", StreamExamples.cheapest(products).orElseThrow().name());
        assertEquals(0, StreamExamples.totalPriceInCents(List.of()));
        assertTrue(StreamExamples.cheapest(List.of()).isEmpty());
        Map<Boolean, List<Product>> parts = products.stream()
                .collect(Collectors.partitioningBy(product -> product.priceInCents() >= 5000));
        assertEquals(2, parts.get(true).size());
        assertEquals(2, parts.get(false).size());
        assertEquals(15, IntStream.rangeClosed(1, 5).reduce(0, Integer::sum));
    }

    @Test
    void pipelinesAreLazyShortCircuitAndCannotBeReused() {
        AtomicInteger evaluations = new AtomicInteger();
        Stream<Integer> pipeline = Stream.of(1, 2, 3).filter(value -> {
            evaluations.incrementAndGet();
            return value == 2;
        });
        assertEquals(0, evaluations.get());
        assertEquals(2, pipeline.findFirst().orElseThrow());
        assertEquals(2, evaluations.get());
        assertThrows(IllegalStateException.class, pipeline::count);
    }

    @Test
    void slicingMatchingAndCollectorsHavePredictableResults() {
        List<Integer> values = List.of(1, 2, 3, 4);
        assertEquals(List.of(2, 3), values.stream().skip(1).limit(2).toList());
        assertTrue(values.stream().anyMatch(value -> value % 2 == 0));
        assertTrue(values.stream().allMatch(value -> value > 0));
        assertFalse(values.stream().noneMatch(value -> value == 3));
        assertTrue(Stream.<Integer>empty().allMatch(value -> value > 0));
        assertEquals("1, 2, 3, 4", values.stream().map(String::valueOf).collect(Collectors.joining(", ")));
        List<Integer> visited = new ArrayList<>();
        values.stream().forEachOrdered(visited::add);
        assertEquals(values, visited);
    }

    @Test
    void productRejectsInvalidStateAndTotalsUseLong() {
        assertThrows(NullPointerException.class, () -> new Product(null, "Category", 1));
        assertThrows(NullPointerException.class, () -> new Product("Name", null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Product("Name", "Category", -1));
        assertEquals(4294967294L, StreamExamples.totalPriceInCents(List.of(
                new Product("A", "Category", Integer.MAX_VALUE),
                new Product("B", "Category", Integer.MAX_VALUE))));
    }
}
