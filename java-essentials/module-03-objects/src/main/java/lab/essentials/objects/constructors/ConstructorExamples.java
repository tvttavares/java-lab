package lab.essentials.objects.constructors;

public class ConstructorExamples {
    public static void main(String[] args) {
        Book noArgument = new Book();
        Book titleOnly = new Book("Java Essentials");
        Book detailed = new Book("Learning Java", 320);
        Book copy = new Book(detailed);

        System.out.println("explicit no-argument constructor: " + noArgument);
        System.out.println("one-argument constructor: " + titleOnly);
        System.out.println("two-argument constructor: " + detailed);
        System.out.println("copy constructor: " + copy);
        System.out.println("copy is a distinct object: " + (copy != detailed));
    }
}
