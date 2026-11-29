package lab.essentials.objects.constructors;

import java.util.Objects;

public class Person {
    private final String name;

    public Person(String name) {
        this.name = Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank");
        }
    }

    public Person(Person source) {
        this(Objects.requireNonNull(source, "source").name);
    }

    public String getName() {
        return name;
    }

    public boolean hasSameName(Person other) {
        return other != null && name.equals(other.name);
    }

    @Override
    public String toString() {
        return "Person[name=" + name + "]";
    }
}
