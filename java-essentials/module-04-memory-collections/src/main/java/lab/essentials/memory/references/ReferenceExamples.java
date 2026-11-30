package lab.essentials.memory.references;

public class ReferenceExamples {
    public static final class Counter {
        private int value;

        public int getValue() {
            return value;
        }

        public void increment() {
            value++;
        }
    }

    public static void incrementPrimitiveAndObject(int number, Counter counter) {
        number++;
        counter.increment();
    }

    public static void reassignReferenceParameter(Counter counter) {
        counter = new Counter();
        counter.increment();
    }

    public static int incrementAndReturn(int number) {
        return number + 1;
    }

    public static void main(String[] args) {
        int number = 1;
        Counter firstName = new Counter();
        Counter alias = firstName;
        incrementPrimitiveAndObject(number, firstName);
        reassignReferenceParameter(firstName);

        System.out.println("primitive caller value: " + number);
        System.out.println("counter through first name: " + firstName.getValue());
        System.out.println("counter through alias: " + alias.getValue());
        number = incrementAndReturn(number);
        System.out.println("primitive after returned assignment: " + number);
        Counter absent = null;
        System.out.println("reference is null: " + (absent == null));
    }
}
