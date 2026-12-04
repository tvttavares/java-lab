package lab.essentials.exceptions.flow;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExceptionFlowTest {
    @Test
    void finallyRunsOnSuccessfulReturnAndPropagation() {
        List<String> events = new ArrayList<>();
        assertEquals(4, ExceptionFlow.propagate(12, 3, events));
        assertEquals(List.of("try", "finally"), events);

        events.clear();
        assertThrows(ArithmeticException.class, () -> ExceptionFlow.propagate(12, 0, events));
        assertEquals(List.of("try", "catch", "finally"), events);
    }

    @Test
    void doesNotSwallowUnexpectedExceptions() {
        IllegalStateException failure = new IllegalStateException("Unexpected operation failure");
        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> ExceptionFlow.useOperation((left, right) -> { throw failure; }, 1, 2)));
    }
}
