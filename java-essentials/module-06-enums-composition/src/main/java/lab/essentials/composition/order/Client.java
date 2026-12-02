package lab.essentials.composition.order;

import java.util.Objects;

public record Client(String name) {
    public Client {
        Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Client name must not be blank");
        }
    }
}
