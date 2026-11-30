package lab.essentials.memory.references;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class ReferenceExamplesTest {
    @Test
    void primitiveArgumentsAreCopiedAndObjectMutationsAreVisibleThroughAliases() {
        int number = 1;
        ReferenceExamples.Counter firstName = new ReferenceExamples.Counter();
        ReferenceExamples.Counter alias = firstName;

        ReferenceExamples.incrementPrimitiveAndObject(number, firstName);
        ReferenceExamples.reassignReferenceParameter(firstName);

        assertEquals(1, number);
        assertEquals(1, firstName.getValue());
        assertEquals(1, alias.getValue());
        assertEquals(2, ReferenceExamples.incrementAndReturn(number));
    }

    @Test
    void fieldsAndArrayElementsReceiveSpecifiedDefaultValues() {
        DefaultValues values = new DefaultValues();
        int[] numbers = new int[2];
        String[] names = new String[2];

        assertEquals(0, values.getCount());
        assertFalse(values.isEnabled());
        assertEquals('\u0000', values.getInitial());
        assertNull(values.getLabel());
        assertNull(values.getNumbers());
        assertEquals(0, numbers[0]);
        assertNull(names[0]);
    }

    @Test
    void returnedObjectRemainsReachableAfterItsCreatingMethodReturns() {
        ScopeExamples.Resource resource = ScopeExamples.returnResourceFromMethod();

        assertEquals("still reachable from the caller", resource.getName());
    }
}
