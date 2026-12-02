package lab.essentials.composition.order;

import java.math.BigDecimal;
import java.util.Objects;

public record Product(String name, BigDecimal price) {
    public Product {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(price, "price");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank");
        }
        if (price.signum() < 0) {
            throw new IllegalArgumentException("Product price must not be negative");
        }
    }
}
