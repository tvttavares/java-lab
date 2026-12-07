package lab.essentials.interfaces.ordering;

import java.util.Objects;

public record Book(int id, String title) implements Comparable<Book> {
    public Book {
        Objects.requireNonNull(title, "title");
    }

    @Override
    public int compareTo(Book other) {
        int byId = Integer.compare(id, other.id);
        return byId != 0 ? byId : title.compareTo(other.title);
    }
}
