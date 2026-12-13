package lab.essentials.functional.lambdas;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.IntBinaryOperator;
import java.util.function.Supplier;

public final class LambdaExamples {
    private LambdaExamples() {
    }

    @FunctionalInterface
    public interface Formatter {
        String format(String value);
    }

    public static String applyFormatter(String value, Formatter formatter) {
        return formatter.format(value);
    }

    public static List<String> methodReferences(List<String> values) {
        return values.stream()
                .map(String::trim)
                .map(value -> value.toUpperCase(Locale.ROOT))
                .toList();
    }

    public static void main(String[] args) {
        Formatter bracketed = value -> "[" + value + "]";
        IntBinaryOperator add = (left, right) -> {
            int sum = left + right;
            return sum;
        };
        String prefix = "Hello, ";
        Formatter greeting = name -> prefix + name;
        Function<String, Integer> parse = Integer::parseInt;
        Supplier<StringBuilder> builder = StringBuilder::new;

        System.out.println(applyFormatter("Java", bracketed));
        System.out.println(add.applyAsInt(2, 3));
        System.out.println(greeting.format("Ada"));
        System.out.println(methodReferences(List.of(" java ", " streams ")));
        System.out.println("Parsed: " + parse.apply("42"));
        System.out.println("Constructor reference: " + builder.get().append("new builder"));
        String separator = "-";
        Function<String, String> wrap = separator::concat;
        System.out.println("Bound method reference: " + wrap.apply("Java"));
    }
}
