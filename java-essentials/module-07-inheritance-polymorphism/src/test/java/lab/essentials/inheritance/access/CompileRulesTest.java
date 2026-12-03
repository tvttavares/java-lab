package lab.essentials.inheritance.access;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import lab.essentials.inheritance.access.base.Account;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompileRulesTest {
    @TempDir
    Path outputDirectory;

    private boolean compiles(String source, String expectedErrorCode) throws IOException, URISyntaxException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull(compiler, "Tests require a JDK, not a JRE");
        Path sourceFile = outputDirectory.resolve("Probe.java");
        Files.writeString(sourceFile, source, StandardCharsets.UTF_8);
        String classpath = Path.of(Account.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager files = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
            Iterable<? extends JavaFileObject> units = files.getJavaFileObjectsFromPaths(List.of(sourceFile));
            boolean success = compiler.getTask(null, files, diagnostics,
                    List.of("-classpath", classpath, "-d", outputDirectory.toString(), "-proc:none"),
                    null, units).call();
            if (expectedErrorCode != null) {
                assertTrue(diagnostics.getDiagnostics().stream().anyMatch(diagnostic ->
                                diagnostic.getKind() == Diagnostic.Kind.ERROR
                                        && diagnostic.getCode().equals(expectedErrorCode)),
                        () -> "Expected " + expectedErrorCode + " in " + diagnostics.getDiagnostics());
            }
            return success;
        }
    }

    @Test
    void protectedReceiverMustBeTheSubclassAcrossPackages() throws Exception {
        String prefix = "package probe; import lab.essentials.inheritance.access.base.Account; "
                + "class Probe extends Account { Probe() { super(\"Ada\"); } ";
        assertTrue(compiles(prefix + "int read(Probe other) { return other.points; } }", null));
        assertFalse(compiles(prefix + "int read(Account other) { return other.points; } }",
                "compiler.err.report.access"));
    }

    @Test
    void abstractClassesAndFinalConstructorsCannotBeInstantiatedOrDeclared() throws Exception {
        assertFalse(compiles("class Probe { final Probe() {} }", "compiler.err.mod.not.allowed.here"));
        assertFalse(compiles("import lab.essentials.inheritance.shapes.Shape; "
                + "class Probe { Shape shape = new Shape(); }", "compiler.err.abstract.cant.be.instantiated"));
    }

    @Test
    void finalMethodsCannotBeOverridden() throws Exception {
        assertFalse(compiles("import lab.essentials.inheritance.payroll.Employee; "
                        + "import java.math.BigDecimal; class Probe extends Employee { "
                        + "Probe() { super(\"Ada\", 1, BigDecimal.ONE); } "
                        + "public BigDecimal payment() { return BigDecimal.ONE; } "
                        + "public String name() { return \"other\"; } }",
                "compiler.err.override.meth"));
    }
}
