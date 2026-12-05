package lab.essentials.files.writing;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WriterExamplesTest {
    @TempDir
    Path directory;

    @Test
    void writesAppendsAndExplicitlyOverwritesUtf8Text() throws IOException {
        Path file = directory.resolve("output.txt");
        WriterExamples.writeText(file.toFile(), "First \u00e9", false);
        WriterExamples.writeText(file.toFile(), " + more", true);
        assertEquals("First \u00e9 + more", Files.readString(file, StandardCharsets.UTF_8));

        WriterExamples.writeText(file.toFile(), "Replaced", false);
        assertEquals("Replaced", Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void bufferedWriterWritesAndAppendsLines() throws IOException {
        Path file = directory.resolve("lines.txt");
        WriterExamples.writeLines(file.toFile(), List.of("one", "two"), false);
        WriterExamples.writeLines(file.toFile(), List.of("three"), true);
        assertEquals(List.of("one", "two", "three"), Files.readAllLines(file, StandardCharsets.UTF_8));
    }

    @Test
    void appendDoesNotInsertASeparatorBeforeExistingContent() throws IOException {
        Path file = directory.resolve("lines.txt");
        WriterExamples.writeText(file.toFile(), "prefix", false);
        WriterExamples.writeLines(file.toFile(), List.of("suffix"), true);
        assertEquals("prefixsuffix" + System.lineSeparator(), Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void propagatesMissingParentDirectoryErrors() {
        Path file = directory.resolve("missing").resolve("output.txt");
        assertThrows(IOException.class, () -> WriterExamples.writeLines(file.toFile(), List.of("x"), false));
    }
}
