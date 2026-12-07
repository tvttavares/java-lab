package lab.essentials.interfaces.ordering;

import java.util.ArrayList;
import java.util.List;

public class OrderingExample {
    public static void main(String[] args) {
        List<Book> books = new ArrayList<>(List.of(
                new Book(3, "Java"), new Book(1, "Patterns"), new Book(2, "Java")));
        books.sort(null);
        System.out.println("Natural order: " + books);
        books.sort(BookOrderings.BY_TITLE_THEN_ID);
        System.out.println("Title order: " + books);
        books.sort(BookOrderings.BY_TITLE_THEN_ID.reversed());
        System.out.println("Reverse title order: " + books);
    }
}
