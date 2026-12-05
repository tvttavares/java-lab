package lab.essentials.files.reading;

import java.io.IOException;
import java.io.Closeable;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReaderExamplesTest {
    @TempDir
    Path directory;

    @Test
    void readsUtf8CharactersAndLinesIncludingEmptyLines() throws IOException {
        Path file = directory.resolve("input.txt");
        String text = "Cafe \u00e9 \uD83D\uDE00\n\nLast line";
        Files.writeString(file, text, StandardCharsets.UTF_8);
        List<String> expected = List.of("Cafe \u00e9 \uD83D\uDE00", "", "Last line");

        assertEquals(text, ReaderExamples.readCharacters(file.toFile()));
        assertEquals(expected, ReaderExamples.readLines(file.toFile()));
        assertEquals(expected, ScannerFileExample.readLines(file.toFile()));
    }

    @Test
    void readsEmptyFiles() throws IOException {
        Path file = Files.createFile(directory.resolve("empty.txt"));
        assertEquals("", ReaderExamples.readCharacters(file.toFile()));
        assertEquals(List.of(), ReaderExamples.readLines(file.toFile()));
        assertEquals(List.of(), ScannerFileExample.readLines(file.toFile()));
    }

    @Test
    void reportsMissingFiles() {
        Path missing = directory.resolve("missing.txt");
        assertThrows(IOException.class, () -> ScannerFileExample.readLines(missing.toFile()));
        assertThrows(IOException.class, () -> ReaderExamples.readCharacters(missing.toFile()));
        assertThrows(IOException.class, () -> ReaderExamples.readLines(missing.toFile()));
    }

    @Test
    void surfacesReadErrorsThatScannerWouldOtherwiseTreatAsEndOfInput() {
        IOException failure = new IOException("Read failed");
        Readable broken = buffer -> { throw failure; };
        try (Scanner scanner = new Scanner(broken)) {
            assertSame(failure, assertThrows(IOException.class, () -> ScannerFileExample.readLines(scanner)));
        }
    }

    @Test
    void surfacesCloseErrorsAndPreservesThemWhenReadingAlsoFails() {
        IOException closeFailure = new IOException("Close failed");
        Scanner closeOnly = new Scanner(new FailingInput(null, closeFailure));
        assertSame(closeFailure, assertThrows(IOException.class, () -> ScannerFileExample.readAndClose(closeOnly)));

        IOException readFailure = new IOException("Read failed");
        Scanner both = new Scanner(new FailingInput(readFailure, closeFailure));
        IOException thrown = assertThrows(IOException.class, () -> ScannerFileExample.readAndClose(both));
        assertSame(readFailure, thrown);
        assertSame(closeFailure, thrown.getSuppressed()[0]);
    }

    private static final class FailingInput implements Readable, Closeable {
        private final IOException readFailure;
        private final IOException closeFailure;

        private FailingInput(IOException readFailure, IOException closeFailure) {
            this.readFailure = readFailure;
            this.closeFailure = closeFailure;
        }

        @Override
        public int read(CharBuffer buffer) throws IOException {
            if (readFailure != null) {
                throw readFailure;
            }
            return -1;
        }

        @Override
        public void close() throws IOException {
            throw closeFailure;
        }
    }
}
