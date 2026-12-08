package lab.essentials.collections.equality;

import java.util.Objects;

public record CollisionKey(String id) {
    public CollisionKey {
        Objects.requireNonNull(id, "id");
    }

    @Override
    public int hashCode() {
        return 42;
    }
}
