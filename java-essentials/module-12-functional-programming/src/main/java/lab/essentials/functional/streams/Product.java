package lab.essentials.functional.streams;

import java.util.Objects;

public record Product(String name, String category, int priceInCents) {
    public Product {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(category, "category");
        if (priceInCents < 0) {
            throw new IllegalArgumentException("priceInCents must not be negative");
        }
    }
}
