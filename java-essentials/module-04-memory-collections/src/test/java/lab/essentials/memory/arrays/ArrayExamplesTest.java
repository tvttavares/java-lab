package lab.essentials.memory.arrays;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class ArrayExamplesTest {
    @Test
    void sumsVectorsAndRectangularMatrices() {
        assertEquals(8, ArrayExamples.sum(new int[] {3, 1, 4}));
        assertEquals(0, ArrayExamples.sum(new int[0]));
        assertEquals(10, ArrayExamples.sumMatrix(new int[][] {{1, 2}, {3, 4}}));
    }

    @Test
    void supportsJaggedMatricesAndCopies() {
        assertEquals(21, ArrayExamples.sumMatrix(ArrayExamples.createJaggedMatrix()));
        int[] source = {3, 1, 4};
        int[] copy = java.util.Arrays.copyOf(source, source.length);

        assertArrayEquals(source, copy);
        assertNotSame(source, copy);
    }
}
