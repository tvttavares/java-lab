package lab.essentials.syntax;

import java.util.Locale;
import java.util.Scanner;

public class InputOutput {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter your name: ");
        String name = scanner.nextLine();
        System.out.print("Enter a number: ");
        double number = scanner.useLocale(Locale.US).nextDouble();
        String message = String.format(Locale.US, "Hello, %s! Your number is %.2f.", name, number);
        System.out.printf("%s%n", message);
    }
}
