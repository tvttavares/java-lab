package lab.essentials.fundamentals;

import java.util.Locale;

public class HelloWorld {
    public static void main(String[] args) {
        String name = args.length == 0 ? "Java" : args[0];
        System.out.printf(Locale.US, "Hello, %s!%n", name);
    }
}
