package lab.essentials.interfaces.defaults;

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

class InterfaceCompileRulesTest {
    @TempDir
    Path directory;

    private boolean compiles(String source) throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull(compiler, "Tests require a JDK");
        Path file = directory.resolve("Probe.java");
        Files.writeString(file, source, StandardCharsets.UTF_8);
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager manager = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
            return compiler.getTask(null, manager, diagnostics,
                    List.of("-d", directory.toString(), "-proc:none"), null,
                    manager.getJavaFileObjectsFromPaths(List.of(file))).call();
        }
    }

    @Test
    void concreteImplementationsMustProvidePublicAbstractMethods() throws IOException {
        String contract = "interface Contract { void run(); } ";
        assertTrue(compiles(contract + "class Probe implements Contract { public void run() {} }"));
        assertFalse(compiles(contract + "class Probe implements Contract {}"));
        assertFalse(compiles(contract + "class Probe implements Contract { void run() {} }"));
        assertTrue(compiles(contract + "abstract class Probe implements Contract {}"));
    }

    @Test
    void unrelatedDefaultsRequireAnExplicitOverride() throws IOException {
        String contracts = "interface A { default String name() { return \"a\"; } } "
                + "interface B { default String name() { return \"b\"; } } ";
        assertFalse(compiles(contracts + "class Probe implements A, B {}"));
        assertTrue(compiles(contracts + "class Probe implements A, B { "
                + "public String name() { return A.super.name(); } }"));
    }
}
