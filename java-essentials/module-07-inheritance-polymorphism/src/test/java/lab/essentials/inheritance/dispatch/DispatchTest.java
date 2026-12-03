package lab.essentials.inheritance.dispatch;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DispatchTest {
    @Test
    void overloadUsesDeclaredTypeWhileOverrideUsesRuntimeType() {
        DispatchExample.Animal animal = new DispatchExample.Dog();
        DispatchExample.Dog dog = new DispatchExample.Dog();

        assertEquals("Animal overload: woof", DispatchExample.describe(animal));
        assertEquals("Dog overload: woof", DispatchExample.describe(dog));
        assertEquals("Animal", DispatchExample.Animal.category());
        assertEquals("Dog", DispatchExample.Dog.category());
    }
}
