package lab.essentials.interfaces.ordering;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderingTest {
    @Test
    void naturalAndAlternativeOrdersUseDifferentKeysAndTieBreakers() {
        Book a = new Book(3, "Java");
        Book b = new Book(1, "Patterns");
        Book c = new Book(2, "Java");
        List<Book> books = new ArrayList<>(List.of(a, b, c));
        books.sort(null);
        assertEquals(List.of(b, c, a), books);
        books.sort(BookOrderings.BY_TITLE_THEN_ID);
        assertEquals(List.of(c, a, b), books);
        books.sort(BookOrderings.BY_TITLE_THEN_ID.reversed());
        assertEquals(List.of(b, a, c), books);
        assertTrue(new Book(1, "A").compareTo(new Book(1, "B")) < 0);
    }

    @Test
    void naturalOrderingIsConsistentWithRecordEquality() {
        Book first = new Book(1, "Java");
        Book same = new Book(1, "Java");
        Book different = new Book(1, "Other");
        assertEquals(first, same);
        assertEquals(0, first.compareTo(same));
        assertEquals(2, new TreeSet<>(List.of(first, same, different)).size());
    }
}
