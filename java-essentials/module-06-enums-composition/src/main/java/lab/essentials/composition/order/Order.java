package lab.essentials.composition.order;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Order {
    private final Client client;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.DRAFT;

    public Order(Client client) {
        this.client = Objects.requireNonNull(client, "client");
    }

    public Client client() {
        return client;
    }

    public OrderStatus status() {
        return status;
    }

    public List<OrderItem> items() {
        return List.copyOf(items);
    }

    public void addItem(Product product, int quantity) {
        requireStatus(OrderStatus.DRAFT);
        items.add(new OrderItem(product, quantity));
    }

    public BigDecimal total() {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : items) {
            total = total.add(item.subtotal());
        }
        return total;
    }

    public void submit() {
        requireStatus(OrderStatus.DRAFT);
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot submit an empty order");
        }
        status = OrderStatus.SUBMITTED;
    }

    public void ship() {
        requireStatus(OrderStatus.SUBMITTED);
        status = OrderStatus.SHIPPED;
    }

    private void requireStatus(OrderStatus expected) {
        if (status != expected) {
            throw new IllegalStateException("Expected " + expected + " but was " + status);
        }
    }

    public static final class OrderItem {
        private final Product product;
        private final int quantity;

        private OrderItem(Product product, int quantity) {
            this.product = Objects.requireNonNull(product, "product");
            if (quantity <= 0) {
                throw new IllegalArgumentException("Quantity must be positive");
            }
            this.quantity = quantity;
        }

        public Product product() {
            return product;
        }

        public int quantity() {
            return quantity;
        }

        public BigDecimal subtotal() {
            return product.price().multiply(BigDecimal.valueOf(quantity));
        }
    }
}
