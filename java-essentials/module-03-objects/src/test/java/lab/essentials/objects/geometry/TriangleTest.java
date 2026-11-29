package lab.essentials.objects.geometry;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TriangleTest {
    @Test
    void traditionalClassAndRecordCalculateTheSameArea() {
        assertEquals(6.0, new Triangle(4, 3).area());
        assertEquals(6.0, new TriangleRecord(4, 3).area());
        assertEquals(new TriangleRecord(4, 3), new TriangleRecord(4, 3));
    }

    @Test
    void rejectsInvalidDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new Triangle(0, 3));
        assertThrows(IllegalArgumentException.class, () -> new TriangleRecord(2, 0));
    }
}
