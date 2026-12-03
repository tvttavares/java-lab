package lab.essentials.inheritance.shapes;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShapeTest {
    @Test
    void calculatesAreasPolymorphically() {
        Shape circle = new Circle(2);
        Shape rectangle = new Rectangle(3, 4);

        assertEquals(4 * Math.PI, circle.area(), 0.000001);
        assertEquals(12.0, rectangle.area(), 0.000001);
        assertEquals(4 * Math.PI + 12, ShapeExample.totalArea(List.of(circle, rectangle)), 0.000001);
        assertTrue(circle.hasLargerAreaThan(rectangle));
        assertEquals(0.0, ShapeExample.totalArea(List.of()));
    }

    @Test
    void rejectsInvalidDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new Circle(0));
        assertThrows(IllegalArgumentException.class, () -> new Circle(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new Rectangle(1, Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> new Rectangle(-1, 2));
    }
}
