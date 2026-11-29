package lab.essentials.objects.methods;

public class ToStringOverrideExample {
    private final String label;

    public ToStringOverrideExample(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return "Example[" + label + "]";
    }

    public static void main(String[] args) {
        ToStringOverrideExample example = new ToStringOverrideExample("overriding");
        System.out.println(example.toString());
        System.out.println(example);
    }
}
