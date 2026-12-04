package lab.essentials.exceptions.flow;

import java.util.List;
import java.util.function.IntBinaryOperator;

public class ExceptionFlow {
    public static int divide(int dividend, int divisor, List<String> events) {
        try {
            events.add("try");
            return dividend / divisor;
        } catch (ArithmeticException exception) {
            events.add("catch");
            throw exception;
        } finally {
            events.add("finally");
        }
    }

    public static int propagate(int dividend, int divisor, List<String> events) {
        return divide(dividend, divisor, events);
    }

    public static int useOperation(IntBinaryOperator operation, int dividend, int divisor) {
        return operation.applyAsInt(dividend, divisor);
    }

    public static void main(String[] args) {
        List<String> events = new java.util.ArrayList<>();
        try {
            System.out.println("Result: " + propagate(12, 0, events));
        } catch (ArithmeticException exception) {
            System.err.println("Cannot divide by zero: " + exception.getMessage());
            exception.printStackTrace(System.err);
        }
        System.out.println("Execution order: " + events);
        System.out.println("Successful result: " + useOperation((left, right) -> left / right, 12, 3));
    }
}
