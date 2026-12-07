package lab.essentials.interfaces.defaults;

import java.util.Objects;

public class Document implements Printable, Shareable {
    private final String content;

    public Document(String content) {
        this.content = Objects.requireNonNull(content, "content");
    }

    @Override
    public String content() {
        return content;
    }

    @Override
    public String describe() {
        return Printable.super.describe() + " / " + Shareable.super.describe();
    }
}
