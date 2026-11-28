package lab.essentials.syntax;

public class Loops {
    public static int sum(int[] numbers) {
        int total = 0;
        for (int number : numbers) {
            total += number;
        }
        return total;
    }

    public static int sumWithFor(int[] numbers) {
        int total = 0;
        for (int index = 0; index < numbers.length; index++) {
            total += numbers[index];
        }
        return total;
    }

    public static int sumWithWhile(int[] numbers) {
        int total = 0;
        int index = 0;
        while (index < numbers.length) {
            total += numbers[index];
            index++;
        }
        return total;
    }

    public static int sumWithDoWhile(int[] numbers) {
        if (numbers.length == 0) {
            return 0;
        }

        int total = 0;
        int index = 0;
        do {
            total += numbers[index];
            index++;
        } while (index < numbers.length);
        return total;
    }

    public static void main(String[] args) {
        int[] numbers = {1, 2, 3};
        for (int i = 0; i < 3; i++) {
            System.out.println("for: " + i);
        }
        int count = 0;
        while (count < 2) {
            System.out.println("while: " + count++);
        }
        do {
            System.out.println("do-while runs at least once");
        } while (false);
        System.out.println("enhanced for sum: " + sum(numbers));
        System.out.println("for sum: " + sumWithFor(numbers));
        System.out.println("while sum: " + sumWithWhile(numbers));
        System.out.println("do-while sum: " + sumWithDoWhile(numbers));
    }
}
