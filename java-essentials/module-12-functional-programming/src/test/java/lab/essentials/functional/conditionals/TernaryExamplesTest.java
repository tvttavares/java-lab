package lab.essentials.functional.conditionals;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TernaryExamplesTest {
    @Test
    void choosesBasedOnTheConditionAndIncludesTheBoundary() {
        assertEquals("standard", TernaryExamples.priceLabel(4999));
        assertEquals("premium", TernaryExamples.priceLabel(5000));
        assertEquals(0, TernaryExamples.absoluteValue(0));
        assertEquals(7, TernaryExamples.absoluteValue(-7));
        assertEquals(7, TernaryExamples.absoluteValue(7));
        assertThrows(ArithmeticException.class, () -> TernaryExamples.absoluteValue(Integer.MIN_VALUE));
    }
}
