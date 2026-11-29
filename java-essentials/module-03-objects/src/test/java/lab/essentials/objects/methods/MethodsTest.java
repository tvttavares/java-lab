package lab.essentials.objects.methods;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MethodsTest {
    @Test
    void overloadsSelectDifferentParameterLists() {
        assertEquals(16.0, MethodOverloadingExamples.area(4));
        assertEquals(12.0, MethodOverloadingExamples.area(4, 3));
        assertEquals("Item: notebook", MethodOverloadingExamples.describe("notebook"));
        assertEquals("Item: notebook, quantity: 2", MethodOverloadingExamples.describe("notebook", 2));
    }

    @Test
    void overridesObjectToString() {
        assertEquals("Example[overriding]", new ToStringOverrideExample("overriding").toString());
    }
}
