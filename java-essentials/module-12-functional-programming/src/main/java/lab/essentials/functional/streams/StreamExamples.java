package lab.essentials.functional.streams;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class StreamExamples {
    private StreamExamples() {
    }

    public static List<Product> sampleProducts() {
        return List.of(
                new Product("Keyboard", "Accessories", 5000),
                new Product("Mouse", "Accessories", 2500),
                new Product("Monitor", "Displays", 15000),
                new Product("Cable", "Accessories", 1000));
    }

    public static List<String> expensiveNamesWithStreams(List<Product> products, int minimumPrice) {
        return products.stream()
                .filter(product -> product.priceInCents() >= minimumPrice)
                .map(Product::name)
                .sorted()
                .collect(Collectors.toList());
    }

    public static List<String> expensiveNamesWithLoops(List<Product> products, int minimumPrice) {
        List<String> names = new ArrayList<>();
        for (Product product : products) {
            if (product.priceInCents() >= minimumPrice) {
                names.add(product.name());
            }
        }
        names.sort(Comparator.naturalOrder());
        return names;
    }

    public static Map<String, List<String>> namesByCategory(List<Product> products) {
        return products.stream().collect(Collectors.groupingBy(
                Product::category,
                LinkedHashMap::new,
                Collectors.mapping(Product::name, Collectors.toList())));
    }

    public static List<String> uniqueWords(List<List<String>> groups) {
        return groups.stream()
                .flatMap(List::stream)
                .distinct()
                .sorted()
                .toList();
    }

    public static long totalPriceInCents(List<Product> products) {
        return products.stream().mapToLong(Product::priceInCents).sum();
    }

    public static Optional<Product> cheapest(List<Product> products) {
        return products.stream().min(Comparator.comparingInt(Product::priceInCents));
    }

    public static void main(String[] args) {
        List<Product> products = sampleProducts();
        System.out.println("Streams: " + expensiveNamesWithStreams(products, 2500));
        System.out.println("Loops: " + expensiveNamesWithLoops(products, 2500));
        System.out.println("Grouped: " + namesByCategory(products));
        System.out.println("Partitioned: " + products.stream().collect(Collectors.partitioningBy(
                product -> product.priceInCents() >= 5000)));
        System.out.println("Unique words: " + uniqueWords(List.of(List.of("java", "streams"), List.of("java", "lambdas"))));
        System.out.println("Page: " + products.stream().map(Product::name).skip(1).limit(2).toList());
        System.out.println("Any display: " + products.stream().anyMatch(product -> product.category().equals("Displays")));
        System.out.println("All nonnegative: " + products.stream().allMatch(product -> product.priceInCents() >= 0));
        System.out.println("No free products: " + products.stream().noneMatch(product -> product.priceInCents() == 0));
        System.out.println("First: " + products.stream().findFirst().orElseThrow());
        System.out.println("Cheapest: " + cheapest(products).orElseThrow());
        System.out.println("Total cents: " + totalPriceInCents(products));
        System.out.println("Reduced sum: " + IntStream.rangeClosed(1, 5).reduce(0, Integer::sum));
        System.out.println("Names: " + products.stream().map(Product::name).collect(Collectors.joining(", ")));
    }
}
