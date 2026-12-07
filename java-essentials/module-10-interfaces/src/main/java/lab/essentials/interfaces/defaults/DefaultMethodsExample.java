package lab.essentials.interfaces.defaults;

public class DefaultMethodsExample {
    public interface DetailedPrintable extends Printable {
        @Override
        default String describe() {
            return "Detailed: " + content();
        }
    }

    public static class DetailedDocument implements DetailedPrintable {
        @Override
        public String content() {
            return "report";
        }
    }

    public static class NamedItem {
        public String describe() {
            return "Class implementation";
        }
    }

    public static class NamedDocument extends NamedItem implements Shareable {
    }

    public static void main(String[] args) {
        Document document = new Document("Quarterly report");
        Printable printable = document;
        Shareable shareable = document;
        System.out.println(printable.describe());
        System.out.println(shareable.describe());
        System.out.println(Printable.category());
        System.out.println(new DetailedDocument().describe());
        System.out.println(new NamedDocument().describe());
    }
}
