package lab.essentials.syntax;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SyntaxTest {
    @Test
    void categorizesScoresAtBoundaries() {
        assertEquals("excellent", ControlFlow.describeScore(90));
        assertEquals("good", ControlFlow.describeScore(70));
        assertEquals("passing", ControlFlow.describeScore(60));
        assertEquals("needs practice", ControlFlow.describeScore(59));
        assertThrows(IllegalArgumentException.class, () -> ControlFlow.describeScore(101));
    }

    @Test
    void sumsAnArray() {
        assertEquals(6, Loops.sum(new int[] {1, 2, 3}));
        assertEquals(0, Loops.sum(new int[0]));
    }

    @Test
    void demonstratesEachLoopFormForNonEmptyAndEmptyArrays() {
        int[] numbers = {1, 2, 3};
        assertEquals(6, Loops.sumWithFor(numbers));
        assertEquals(6, Loops.sumWithWhile(numbers));
        assertEquals(6, Loops.sumWithDoWhile(numbers));

        int[] empty = new int[0];
        assertEquals(0, Loops.sumWithFor(empty));
        assertEquals(0, Loops.sumWithWhile(empty));
        assertEquals(0, Loops.sumWithDoWhile(empty));
    }

    @Test
    void performsArithmeticWithIntegerSemantics() {
        assertEquals(12, ArithmeticOperators.add(7, 5));
        assertEquals(2, ArithmeticOperators.subtract(7, 5));
        assertEquals(35, ArithmeticOperators.multiply(7, 5));
        assertEquals(1, ArithmeticOperators.divide(7, 5));
        assertEquals(2, ArithmeticOperators.remainder(7, 5));
        assertThrows(ArithmeticException.class, () -> ArithmeticOperators.divide(7, 0));
        assertThrows(ArithmeticException.class, () -> ArithmeticOperators.remainder(7, 0));
    }

    @Test
    void demonstratesPrimitiveNarrowingAndWrapperParsing() {
        assertEquals(9, CastingExamples.truncateToInt(9.75));
    }

    @Test
    void evaluatesComparisonLogicalAndIfElseExamples() {
        assertEquals(true, ConditionalsAndOperators.isGreaterThan(3, 2));
        assertEquals(true, ConditionalsAndOperators.isLessThan(2, 3));
        assertEquals(true, ConditionalsAndOperators.isAtLeast(3, 3));
        assertEquals(true, ConditionalsAndOperators.isAtMost(3, 3));
        assertEquals(true, ConditionalsAndOperators.areEqual(3, 3));
        assertEquals(true, ConditionalsAndOperators.areDifferent(3, 2));
        assertEquals(true, ConditionalsAndOperators.isInOpenInterval(3, 2, 4));
        assertEquals(true, ConditionalsAndOperators.isOutsideClosedInterval(5, 2, 4));
        assertEquals(true, ConditionalsAndOperators.isNotPositive(0));
        assertEquals("positive", ConditionalsAndOperators.describeNumber(1));
        assertEquals("negative", ConditionalsAndOperators.describeNumber(-1));
        assertEquals("zero", ConditionalsAndOperators.describeNumber(0));
        assertEquals(false, ConditionalsAndOperators.hasSafePositiveLength(null));
        assertEquals(false, ConditionalsAndOperators.hasSafePositiveLength(""));
        assertEquals(true, ConditionalsAndOperators.hasSafePositiveLength("Java"));
    }

    @Test
    void manipulatesBitMasks() {
        int read = 0b0001;
        int write = 0b0010;
        int execute = 0b0100;
        int permissions = read | write;

        assertEquals(true, BitwiseOperators.hasPermission(permissions, read));
        assertEquals(false, BitwiseOperators.hasPermission(permissions, execute));
        assertEquals(0b0111, BitwiseOperators.grantPermission(permissions, execute));
        assertEquals(0b0001, BitwiseOperators.togglePermission(permissions, write));
        assertEquals(0b0001, BitwiseOperators.removePermission(permissions, write));
        assertEquals(-6, ~5);
        assertEquals(10, 5 << 1);
        assertEquals(-4, -8 >> 1);
        assertEquals(2_147_483_644, -8 >>> 1);
    }

    @Test
    void demonstratesStringOperationsAndFormatting() {
        assertEquals("java lab: learn java", Strings.normalize("  Java Lab: learn Java  "));
        assertEquals("Java", "  Java  ".trim());
        assertEquals("Java", "Java Lab".substring(0, 4));
        assertEquals("Gradle Lab", "Java Lab".replace("Java", "Gradle"));
        assertEquals(5, "Java Lab".indexOf("Lab"));
        assertEquals(-1, "Java".indexOf("Kotlin"));
        assertEquals("red, green, blue", String.join(", ", "red,green,blue".split(",")));
        assertEquals("$12.50", Strings.formatAmount(12.5));
    }
}
