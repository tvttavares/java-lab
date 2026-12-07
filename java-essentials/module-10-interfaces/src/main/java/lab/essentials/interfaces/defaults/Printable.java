package lab.essentials.interfaces.defaults;

public interface Printable {
    String content();

    default String describe() {
        return label("Printable");
    }

    private String label(String type) {
        return type + ": " + content();
    }

    static String category() {
        return "documents";
    }
}
