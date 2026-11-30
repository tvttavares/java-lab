package lab.essentials.memory.references;

public class ScopeExamples {
    public static final class Resource {
        private final String name;

        public Resource(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    public static Resource returnResourceFromMethod() {
        Resource local = new Resource("still reachable from the caller");
        return local;
    }

    public static void createTemporaryResource() {
        Resource local = new Resource("no reference escapes this method");
        System.out.println("inside method: " + local.getName());
    }

    public static void main(String[] args) {
        Resource returned = returnResourceFromMethod();
        System.out.println("after method returns: " + returned.getName());

        createTemporaryResource();
        {
            int blockLocal = 25;
            System.out.println("inside block: " + blockLocal);
        }
        System.out.println("The block-local name is no longer in scope.");
        System.out.println("Garbage collection timing is not guaranteed.");
    }
}
