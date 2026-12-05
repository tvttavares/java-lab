package lab.essentials.files.writing;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class WriterExamples {
    public static void writeText(File file, String text, boolean append) throws IOException {
        try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8, append)) {
            writer.write(text);
        }
    }

    public static void writeLines(File file, List<String> lines, boolean append) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8, append))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2 || !(args[0].equals("overwrite") || args[0].equals("append"))) {
            throw new IllegalArgumentException("Expected: overwrite|append output-file");
        }
        boolean append = args[0].equals("append");
        writeLines(new File(args[1]), List.of("First line", "Second line"), append);
        System.out.println("Wrote two lines to " + args[1] + " (mode: " + args[0] + ")");
    }
}
