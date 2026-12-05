package lab.essentials.files.reading;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ScannerFileExample {
    public static List<String> readLines(File file) throws IOException {
        return readAndClose(new Scanner(file, StandardCharsets.UTF_8));
    }

    static List<String> readAndClose(Scanner scanner) throws IOException {
        List<String> lines;
        try (scanner) {
            lines = readLines(scanner);
        } catch (IOException readFailure) {
            IOException closeFailure = scanner.ioException();
            if (closeFailure != null && closeFailure != readFailure) {
                readFailure.addSuppressed(closeFailure);
            }
            throw readFailure;
        }
        if (scanner.ioException() != null) {
            throw scanner.ioException();
        }
        return lines;
    }

    static List<String> readLines(Scanner scanner) throws IOException {
        List<String> lines = new ArrayList<>();
        while (scanner.hasNextLine()) {
            lines.add(scanner.nextLine());
        }
        // Scanner treats underlying read errors as end-of-input; surface them explicitly.
        if (scanner.ioException() != null) {
            throw scanner.ioException();
        }
        return lines;
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException("Expected one argument: input file");
        }
        for (String line : readLines(new File(args[0]))) {
            System.out.println(line);
        }
    }
}
