package lab.essentials.objects.members;

public class StaticMembersExamples {
    private static int instancesCreated;
    public static final int MAX_ATTEMPTS = 3;

    private final int instanceNumber;

    public StaticMembersExamples() {
        instancesCreated++;
        instanceNumber = instancesCreated;
    }

    public int getInstanceNumber() {
        return instanceNumber;
    }

    public static int getInstancesCreated() {
        return instancesCreated;
    }

    public static void main(String[] args) {
        StaticMembersExamples first = new StaticMembersExamples();
        StaticMembersExamples second = new StaticMembersExamples();

        System.out.println("first object's number: " + first.getInstanceNumber());
        System.out.println("second object's number: " + second.getInstanceNumber());
        System.out.println("shared number created: " + StaticMembersExamples.getInstancesCreated());
        System.out.println("shared constant: " + StaticMembersExamples.MAX_ATTEMPTS);
    }
}
