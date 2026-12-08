package lab.essentials.collections.generics;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenericCompileRulesTest {
    @TempDir
    Path directory;

    private boolean compiles(String source) throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull(compiler, "Tests require a JDK");
        Path file = directory.resolve("Probe.java");
        Files.writeString(file, "import java.util.*; " + source, StandardCharsets.UTF_8);
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager manager = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
            return compiler.getTask(null, manager, diagnostics,
                    List.of("-d", directory.toString(), "-proc:none"), null,
                    manager.getJavaFileObjectsFromPaths(List.of(file))).call();
        }
    }

    @Test
    void genericsAreInvariantButWildcardsAllowSafeViews() throws IOException {
        assertFalse(compiles("class Probe { List<Number> values = new ArrayList<Integer>(); }"));
        assertTrue(compiles("class Probe { List<? extends Number> values = new ArrayList<Integer>(); "
                + "Number value = values.get(0); }"));
        assertFalse(compiles("class Probe { void add(List<? extends Number> values) { values.add(1); } }"));
        assertTrue(compiles("class Probe { void add(List<? super Integer> values) { values.add(1); "
                + "Object value = values.get(0); } }"));
        assertFalse(compiles("class Probe { void add(List<?> values) { values.add(\"x\"); } }"));
    }
}
