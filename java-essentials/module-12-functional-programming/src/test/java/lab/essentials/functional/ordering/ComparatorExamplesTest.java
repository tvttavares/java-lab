package lab.essentials.functional.ordering;

import java.util.List;
import lab.essentials.functional.streams.Product;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ComparatorExamplesTest {
    @Test
    void sortsByPriceThenNameWithoutChangingTheInput() {
        Product mouse = new Product("Mouse", "Accessories", 2500);
        Product keyboard = new Product("Keyboard", "Accessories", 2500);
        Product monitor = new Product("Monitor", "Displays", 15000);
        List<Product> products = List.of(monitor, mouse, keyboard);
        assertEquals(List.of(keyboard, mouse, monitor), ComparatorExamples.sortedByPrice(products));
        assertEquals(List.of(monitor, mouse, keyboard), products);
        assertTrue(ComparatorExamples.BY_PRICE_THEN_NAME.reversed().compare(monitor, mouse) < 0);
        assertEquals(List.of(), ComparatorExamples.sortedByPrice(List.of()));
    }
}
