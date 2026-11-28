package lab.essentials.syntax;

public class CastingExamples {
    public static int truncateToInt(double value) {
        return (int) value;
    }

    public static void main(String[] args) {
        int wholeNumber = 42;
        long widenedInteger = wholeNumber;
        double widenedDecimal = widenedInteger;
        double decimal = 9.75;
        int narrowedInteger = (int) decimal;
        byte narrowedByte = (byte) 130;

        // Boxing converts a primitive value to its wrapper type; unboxing reads its primitive value.
        Integer boxed = wholeNumber;
        int unboxed = boxed;
        Integer parsedWrapper = Integer.valueOf("123");
        int parsedPrimitive = Integer.parseInt("123");
        Double parsedDecimal = Double.valueOf("3.5");

        System.out.println("widened integer: " + widenedInteger);
        System.out.println("widened decimal: " + widenedDecimal);
        System.out.println("narrowed 9.75 to int (fraction discarded): " + narrowedInteger);
        System.out.println("narrowed 130 to byte (overflow wraps): " + narrowedByte);
        System.out.println("boxed and unboxed value: " + unboxed);
        System.out.println("parsed wrapper: " + parsedWrapper);
        System.out.println("parsed primitive: " + parsedPrimitive);
        System.out.println("parsed decimal wrapper: " + parsedDecimal);
    }
}
