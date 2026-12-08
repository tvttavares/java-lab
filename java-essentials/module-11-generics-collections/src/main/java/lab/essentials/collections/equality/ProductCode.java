package lab.essentials.collections.equality;

import java.util.Objects;

public final class ProductCode {
    private final String code;

    public ProductCode(String code) {
        this.code = Objects.requireNonNull(code, "code");
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof ProductCode product && code.equals(product.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return code;
    }
}
