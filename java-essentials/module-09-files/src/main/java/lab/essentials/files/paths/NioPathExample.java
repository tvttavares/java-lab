package lab.essentials.files.paths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class NioPathExample {
    public static List<String> readLines(Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException("Expected one argument: input file");
        }
        Path path = Path.of(args[0]);
        System.out.println("Normalized path: " + path.toAbsolutePath().normalize());
        System.out.println("File name: " + path.getFileName());
        for (String line : readLines(path)) {
            System.out.println(line);
        }
    }
}
