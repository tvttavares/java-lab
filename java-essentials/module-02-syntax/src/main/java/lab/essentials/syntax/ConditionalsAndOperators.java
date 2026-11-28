package lab.essentials.syntax;

public class ConditionalsAndOperators {
    public static boolean isGreaterThan(int left, int right) {
        return left > right;
    }

    public static boolean isLessThan(int left, int right) {
        return left < right;
    }

    public static boolean isAtLeast(int value, int minimum) {
        return value >= minimum;
    }

    public static boolean isAtMost(int value, int maximum) {
        return value <= maximum;
    }

    public static boolean areEqual(int left, int right) {
        return left == right;
    }

    public static boolean areDifferent(int left, int right) {
        return left != right;
    }

    public static boolean isInOpenInterval(int value, int lower, int upper) {
        return value > lower && value < upper;
    }

    public static boolean isOutsideClosedInterval(int value, int lower, int upper) {
        return value < lower || value > upper;
    }

    public static boolean isNotPositive(int value) {
        return !(value > 0);
    }

    public static String describeNumber(int number) {
        if (number > 0) {
            return "positive";
        } else if (number < 0) {
            return "negative";
        } else {
            return "zero";
        }
    }

    public static boolean hasSafePositiveLength(String text) {
        // The second condition runs only when text is non-null.
        return text != null && text.length() > 0;
    }

    public static void main(String[] args) {
        int left = 8;
        int right = 5;
        System.out.println("8 > 5: " + isGreaterThan(left, right));
        System.out.println("8 < 5: " + isLessThan(left, right));
        System.out.println("8 >= 8: " + isAtLeast(left, left));
        System.out.println("5 <= 8: " + isAtMost(right, left));
        System.out.println("8 == 8: " + areEqual(left, left));
        System.out.println("8 != 5: " + areDifferent(left, right));
        System.out.println("8 between 5 and 10: " + isInOpenInterval(left, 5, 10));
        System.out.println("12 outside 5 to 10: " + isOutsideClosedInterval(12, 5, 10));
        System.out.println("not positive (-1): " + isNotPositive(-1));
        System.out.println("describe -3: " + describeNumber(-3));
        System.out.println("null has safe positive length: " + hasSafePositiveLength(null));
    }
}
