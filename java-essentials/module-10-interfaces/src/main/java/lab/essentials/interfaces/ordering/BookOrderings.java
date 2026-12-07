package lab.essentials.interfaces.ordering;

import java.util.Comparator;

public final class BookOrderings {
    private BookOrderings() {
    }

    public static final Comparator<Book> BY_TITLE_THEN_ID =
            Comparator.comparing(Book::title).thenComparingInt(Book::id);
}
