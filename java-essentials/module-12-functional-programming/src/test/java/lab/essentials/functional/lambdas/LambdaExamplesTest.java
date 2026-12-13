package lab.essentials.functional.lambdas;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class LambdaExamplesTest {
    @Test
    void acceptsLambdaAndMethodReferenceAsBehavior() {
        assertEquals("[Java]", LambdaExamples.applyFormatter("Java", value -> "[" + value + "]"));
        assertEquals("JAVA", LambdaExamples.applyFormatter("java", String::toUpperCase));
        assertEquals(List.of("JAVA", "STREAMS"), LambdaExamples.methodReferences(List.of(" java ", " streams ")));
    }

    @Test
    void constructorAndBoundReferencesUseTheirTargetTypes() {
        Supplier<StringBuilder> factory = StringBuilder::new;
        Function<String, String> prefix = "Hello, "::concat;
        assertNotSame(factory.get(), factory.get());
        assertEquals("Hello, Ada", prefix.apply("Ada"));
    }
}
