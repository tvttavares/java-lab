package lab.essentials.functional.conditionals;

import java.util.List;

public final class TernaryExamples {
    private TernaryExamples() {
    }

    public static String priceLabel(int priceInCents) {
        return priceInCents >= 5000 ? "premium" : "standard";
    }

    public static int absoluteValue(int value) {
        return value < 0 ? Math.negateExact(value) : value;
    }

    public static void main(String[] args) {
        System.out.println("Price label: " + priceLabel(5000));
        System.out.println("Absolute value: " + absoluteValue(-7));
        System.out.println("Labels: " + List.of(1000, 5000).stream().map(TernaryExamples::priceLabel).toList());
        String name = null;
        System.out.println("Display name: " + (name == null ? "Guest" : name));
    }
}
