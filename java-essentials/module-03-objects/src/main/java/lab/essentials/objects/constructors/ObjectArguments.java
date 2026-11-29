package lab.essentials.objects.constructors;

import java.util.Objects;

public class ObjectArguments {
    private final Person recipient;

    public ObjectArguments(Person recipient) {
        this.recipient = Objects.requireNonNull(recipient, "recipient");
    }

    public String greetingFor(Person person) {
        Objects.requireNonNull(person, "person");
        return "Hello, " + person.getName() + "!";
    }

    public String greetingForRecipient() {
        return greetingFor(recipient);
    }

    public static void main(String[] args) {
        Person recipient = new Person("Ada");
        ObjectArguments example = new ObjectArguments(recipient);
        System.out.println(example.greetingFor(new Person("Grace")));
        System.out.println(example.greetingForRecipient());
    }
}
