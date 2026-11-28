package lab.essentials.syntax;

public class ArithmeticOperators {
    public static int add(int left, int right) {
        return left + right;
    }

    public static int subtract(int left, int right) {
        return left - right;
    }

    public static int multiply(int left, int right) {
        return left * right;
    }

    public static int divide(int dividend, int divisor) {
        return dividend / divisor;
    }

    public static int remainder(int dividend, int divisor) {
        return dividend % divisor;
    }

    public static void main(String[] args) {
        int left = 17;
        int right = 5;

        System.out.println("addition: " + left + " + " + right + " = " + add(left, right));
        System.out.println("subtraction: " + left + " - " + right + " = " + subtract(left, right));
        System.out.println("multiplication: " + left + " * " + right + " = " + multiply(left, right));
        System.out.println("integer division: " + left + " / " + right + " = " + divide(left, right));
        System.out.println("remainder: " + left + " % " + right + " = " + remainder(left, right));
        System.out.println("floating-point division: " + (double) left / right);
    }
}
