package lab.essentials.objects.constructors;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConstructorsTest {
    @Test
    void constructorsCanChainAndCreateAnIndependentCopy() {
        Book defaultBook = new Book();
        Book titleOnlyBook = new Book("Java Essentials");
        Book original = new Book("Learning Java", 320);
        Book copy = new Book(original);

        assertEquals("Untitled", defaultBook.getTitle());
        assertEquals(0, titleOnlyBook.getPageCount());
        assertEquals(original.toString(), copy.toString());
        assertNotSame(original, copy);
        assertThrows(IllegalArgumentException.class, () -> new Book("Invalid", -1));
        assertThrows(NullPointerException.class, () -> new Book((Book) null));
    }

    @Test
    void objectsCanBePassedToConstructorsAndMethods() {
        Person ada = new Person("Ada");
        ObjectArguments example = new ObjectArguments(ada);
        Person copy = new Person(ada);

        assertEquals("Hello, Grace!", example.greetingFor(new Person("Grace")));
        assertEquals("Hello, Ada!", example.greetingForRecipient());
        assertTrue(ada.hasSameName(copy));
        assertNotSame(ada, copy);
        assertThrows(NullPointerException.class, () -> example.greetingFor(null));
        assertThrows(NullPointerException.class, () -> new ObjectArguments(null));
        assertThrows(IllegalArgumentException.class, () -> new Person(" "));
    }
}
