package lab.essentials.files.paths;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FilePathExampleTest {
    @TempDir
    Path directory;

    @Test
    void constructsPathsListsEntriesAndReadsUsingNio() throws IOException {
        Path file = directory.resolve("input.txt");
        Files.writeString(file, "first\nsecond", StandardCharsets.UTF_8);
        Files.createDirectory(directory.resolve("subfolder"));

        File child = FilePathExample.child(directory.toFile(), "input.txt");
        assertEquals(file.toFile(), child);
        assertTrue(child.isFile());
        assertEquals(List.of("input.txt", "subfolder"),
                java.util.Arrays.stream(FilePathExample.children(directory.toFile())).map(File::getName).toList());
        assertEquals(List.of("first", "second"), NioPathExample.readLines(file));
    }

    @Test
    void reportsMissingFilesAndNonDirectories() throws IOException {
        Path missing = directory.resolve("missing");
        assertThrows(IOException.class, () -> FilePathExample.children(missing.toFile()));
        assertThrows(IOException.class, () -> NioPathExample.readLines(missing));
        Path file = Files.createFile(directory.resolve("regular.txt"));
        assertThrows(IOException.class, () -> FilePathExample.children(file.toFile()));
    }
}
