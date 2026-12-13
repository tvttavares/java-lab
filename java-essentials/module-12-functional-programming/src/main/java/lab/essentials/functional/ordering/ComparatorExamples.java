package lab.essentials.functional.ordering;

import java.util.Comparator;
import java.util.List;
import lab.essentials.functional.streams.Product;

public final class ComparatorExamples {
    private ComparatorExamples() {
    }

    public static final Comparator<Product> BY_PRICE_THEN_NAME =
            Comparator.comparingInt(Product::priceInCents).thenComparing(Product::name);

    public static List<Product> sortedByPrice(List<Product> products) {
        return products.stream().sorted(BY_PRICE_THEN_NAME).toList();
    }

    public static void main(String[] args) {
        List<Product> products = List.of(
                new Product("Mouse", "Accessories", 2500),
                new Product("Keyboard", "Accessories", 2500),
                new Product("Monitor", "Displays", 15000));
        System.out.println("Price, then name: " + sortedByPrice(products));
        System.out.println("Descending: " + products.stream().sorted(BY_PRICE_THEN_NAME.reversed()).toList());
        System.out.println("Input unchanged: " + products);
    }
}
