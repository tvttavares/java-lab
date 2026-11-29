package lab.essentials.objects.members;

public class AccessLevels {
    public String publicValue = "public";
    protected String protectedValue = "protected";
    String packagePrivateValue = "package-private";
    private String privateValue = "private";

    public String getPrivateValue() {
        return privateValue;
    }

    private void clearPrivateValue() {
        privateValue = "";
    }

    public void clearPrivateValueThroughPublicOperation() {
        clearPrivateValue();
    }
}
