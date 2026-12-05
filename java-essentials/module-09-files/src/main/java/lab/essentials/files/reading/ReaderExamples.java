package lab.essentials.files.reading;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ReaderExamples {
    public static String readCharacters(File file) throws IOException {
        StringBuilder text = new StringBuilder();
        try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            int character;
            while ((character = reader.read()) != -1) {
                text.append((char) character);
            }
        }
        return text.toString();
    }

    public static List<String> readLines(File file) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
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
        File file = new File(args[0]);
        System.out.println("Characters:");
        System.out.print(readCharacters(file));
        System.out.println();
        System.out.println("Lines:");
        for (String line : readLines(file)) {
            System.out.println(line);
        }
    }
}
