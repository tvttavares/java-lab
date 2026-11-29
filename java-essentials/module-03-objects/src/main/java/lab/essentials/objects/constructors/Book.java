package lab.essentials.objects.constructors;

import java.util.Objects;

public class Book {
    private final String title;
    private final int pageCount;

    public Book() {
        this("Untitled");
    }

    public Book(String title) {
        this(title, 0);
    }

    public Book(String title, int pageCount) {
        this.title = Objects.requireNonNull(title, "title");
        if (pageCount < 0) {
            throw new IllegalArgumentException("Page count must not be negative");
        }
        this.pageCount = pageCount;
    }

    public Book(Book source) {
        this(Objects.requireNonNull(source, "source").title, source.pageCount);
    }

    public String getTitle() {
        return title;
    }

    public int getPageCount() {
        return pageCount;
    }

    @Override
    public String toString() {
        return "Book[title=" + title + ", pageCount=" + pageCount + "]";
    }
}
