package aoc.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class InputReader {

    public static List<String> read(String resourcePath) {
        try {
            var url = InputReader.class.getClassLoader().getResource(resourcePath);
            if (url == null) throw new RuntimeException("Resource not found: " + resourcePath);
            return Files.readAllLines(Path.of(url.toURI()));
        } catch (Exception e) {
            throw new RuntimeException("Failed to load input: " + resourcePath, e);
        }
    }

    public static String readAsString(String resourcePath) {
        return String.join("\n", read(resourcePath));
    }
}
