package lab.essentials.composition.order;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderTest {
    private final Client client = new Client("Taylor");
    private final Product notebook = new Product("Notebook", new BigDecimal("12.50"));
    private final Order order = new Order(client);

    @Test
    void calculatesSubtotalsAndTransitionsThroughTheLifecycle() {
        order.addItem(notebook, 2);
        order.addItem(new Product("Pen", new BigDecimal("1.25")), 4);

        assertSame(client, order.client());
        assertSame(notebook, order.items().get(0).product());
        assertEquals(new BigDecimal("25.00"), order.items().get(0).subtotal());
        assertEquals(new BigDecimal("30.00"), order.total());
        assertEquals(OrderStatus.DRAFT, order.status());
        order.submit();
        assertEquals(OrderStatus.SUBMITTED, order.status());
        order.ship();
        assertEquals(OrderStatus.SHIPPED, order.status());
        assertEquals("Shipped", order.status().label());
    }

    @Test
    void rejectsInvalidTransitionsAndPreservesState() {
        assertThrows(IllegalStateException.class, order::ship);
        assertThrows(IllegalStateException.class, order::submit);
        assertEquals(OrderStatus.DRAFT, order.status());

        order.addItem(notebook, 1);
        order.submit();
        assertThrows(IllegalStateException.class, order::submit);
        assertThrows(IllegalStateException.class, () -> order.addItem(notebook, 1));
        order.ship();
        assertThrows(IllegalStateException.class, order::ship);
        assertEquals(OrderStatus.SHIPPED, order.status());
        assertEquals(new BigDecimal("12.50"), order.total());
    }

    @Test
    void validatesInputsAndProtectsItemCollection() {
        assertThrows(NullPointerException.class, () -> new Order(null));
        assertThrows(IllegalArgumentException.class, () -> new Client(" "));
        assertThrows(IllegalArgumentException.class, () -> new Product("Invalid", new BigDecimal("-1")));
        assertThrows(NullPointerException.class, () -> order.addItem(null, 1));
        assertThrows(IllegalArgumentException.class, () -> order.addItem(notebook, 0));
        assertEquals(BigDecimal.ZERO, order.total());

        order.addItem(notebook, 1);
        List<Order.OrderItem> snapshot = order.items();
        assertThrows(UnsupportedOperationException.class, () -> snapshot.clear());
        order.addItem(notebook, 2);
        assertEquals(1, snapshot.size());
        assertEquals(2, order.items().size());
    }
}
