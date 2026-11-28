package lab.essentials.syntax;

import java.util.Arrays;
import java.util.Locale;

public class Strings {
    public static String normalize(String text) {
        return text.trim().toLowerCase(Locale.ROOT);
    }

    public static String formatAmount(double amount) {
        return String.format(Locale.US, "$%.2f", amount);
    }

    public static void main(String[] args) {
        String text = "  Java Lab: learn Java  ";
        System.out.println("trim: [" + text.trim() + "]");
        System.out.println("strip: [" + text.strip() + "]");
        System.out.println("toLowerCase: " + text.toLowerCase(Locale.ROOT));
        System.out.println("substring(2, 6): " + text.substring(2, 6));
        System.out.println("replace: " + text.replace("Java", "Gradle"));
        System.out.println("indexOf(\"Lab\"): " + text.indexOf("Lab"));
        System.out.println("split: " + Arrays.toString("red,green,blue".split(",")));
        System.out.println("String.format: " + formatAmount(12.5));
        System.out.printf(Locale.US, "printf: item=%s, quantity=%d, price=$%.2f%n", "book", 2, 4.5);
        System.out.println("normalized: " + normalize(text));
        System.out.println("contains Java: " + text.contains("Java"));
        StringBuilder builder = new StringBuilder("Java");
        builder.append(' ').append("Essentials");
        System.out.println(builder);
    }
}
