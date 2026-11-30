package lab.essentials.memory.arrays;

import java.util.Arrays;

public class ArrayExamples {
    public static int sum(int[] values) {
        int total = 0;
        for (int value : values) {
            total += value;
        }
        return total;
    }

    public static int sumMatrix(int[][] matrix) {
        int total = 0;
        for (int[] row : matrix) {
            for (int value : row) {
                total += value;
            }
        }
        return total;
    }

    public static int[][] createJaggedMatrix() {
        return new int[][] {
                {1, 2, 3},
                {4},
                {5, 6}
        };
    }

    public static void main(String[] args) {
        int[] numbers = {3, 1, 4};
        int[] copy = Arrays.copyOf(numbers, numbers.length);
        Arrays.sort(copy);
        int[][] matrix = {{1, 2}, {3, 4}};
        int[][] jagged = createJaggedMatrix();

        System.out.println("original vector: " + Arrays.toString(numbers));
        System.out.println("sorted copy: " + Arrays.toString(copy));
        System.out.println("matrix: " + Arrays.deepToString(matrix));
        System.out.println("jagged matrix: " + Arrays.deepToString(jagged));
        System.out.println("vector sum: " + sum(numbers));
        System.out.println("matrix sum: " + sumMatrix(matrix));
    }
}
