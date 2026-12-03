package lab.essentials.inheritance.dispatch;

public class DispatchExample {
    public static class Animal {
        public String sound() {
            return "animal";
        }

        public static String category() {
            return "Animal";
        }
    }

    public static class Dog extends Animal {
        @Override
        public String sound() {
            return "woof";
        }

        public static String category() {
            return "Dog";
        }
    }

    public static String describe(Animal animal) {
        return "Animal overload: " + animal.sound();
    }

    public static String describe(Dog dog) {
        return "Dog overload: " + dog.sound();
    }

    public static void main(String[] args) {
        Animal animal = new Dog();
        Dog dog = new Dog();
        System.out.println(describe(animal));
        System.out.println(describe(dog));
        System.out.println("Static method via Animal: " + Animal.category());
        System.out.println("Static method via Dog: " + Dog.category());
    }
}
