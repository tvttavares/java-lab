package lab.essentials.jdbc.model;

import java.util.Objects;

/** A null ID means not yet inserted; DAO insert returns a new record with its generated ID. */
public record Department(Integer id, String name) {
    public Department {
        Objects.requireNonNull(name, "name");
        if ((id != null && id <= 0) || name.isBlank()) {
            throw new IllegalArgumentException("Department requires a positive ID (or null) and a nonblank name");
        }
    }
}
