package lab.essentials.functional.streams;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class StreamLifecycleExamples {
    private StreamLifecycleExamples() {
    }

    public static void main(String[] args) {
        Stream<String> pipeline = List.of("Ada", "Bob", "Alice").stream()
                .filter(name -> {
                    System.out.println("Checking " + name);
                    return name.startsWith("A");
                });
        System.out.println("Pipeline created; nothing has been checked yet.");
        System.out.println("First match: " + pipeline.findFirst().orElse("none"));

        Optional<String> missing = Optional.empty();
        System.out.println("Lazy fallback: " + missing.orElseGet(() -> "Guest"));
        System.out.println("Parallel sum: " + List.of(1, 2, 3, 4).parallelStream()
                .reduce(0, Integer::sum));
    }
}
