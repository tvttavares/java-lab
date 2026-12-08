package lab.essentials.collections.equality;

import java.util.Objects;

public record CustomerKey(String id) {
    public CustomerKey {
        Objects.requireNonNull(id, "id");
    }
}
