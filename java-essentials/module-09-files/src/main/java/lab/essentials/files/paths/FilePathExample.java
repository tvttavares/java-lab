package lab.essentials.files.paths;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;

public class FilePathExample {
    public static File[] children(File directory) throws IOException {
        if (!directory.isDirectory()) {
            throw new IOException("Not an accessible directory: " + directory);
        }
        File[] children = directory.listFiles();
        if (children == null) {
            throw new IOException("Unable to list directory: " + directory);
        }
        Arrays.sort(children, Comparator.comparing(File::getName));
        return children;
    }

    public static File child(File directory, String name) {
        return new File(Objects.requireNonNull(directory, "directory"), Objects.requireNonNull(name, "name"));
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException("Expected one argument: directory");
        }
        File directory = new File(args[0]);
        System.out.println("Path: " + directory.getPath());
        System.out.println("Absolute path: " + directory.getAbsolutePath());
        System.out.println("Canonical path: " + directory.getCanonicalPath());
        System.out.println("Name: " + directory.getName());
        System.out.println("Parent: " + directory.getAbsoluteFile().getParent());
        for (File entry : children(directory)) {
            System.out.println((entry.isDirectory() ? "Directory: " : "Entry: ") + entry.getName());
        }
    }
}
