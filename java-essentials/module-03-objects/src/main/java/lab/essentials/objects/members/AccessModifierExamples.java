package lab.essentials.objects.members;

public class AccessModifierExamples {
    public static void main(String[] args) {
        AccessLevels values = new AccessLevels();

        System.out.println(values.publicValue);
        System.out.println(values.protectedValue);
        System.out.println(values.packagePrivateValue);
        System.out.println(values.getPrivateValue());
        values.clearPrivateValueThroughPublicOperation();
        System.out.println("after calling a public operation: [" + values.getPrivateValue() + "]");
    }
}
