package lab.essentials.composition.worker;

import java.util.Objects;

public record Department(String name) {
    public Department {
        Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Department name must not be blank");
        }
    }
}
