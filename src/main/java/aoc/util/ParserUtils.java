package aoc.util;

import java.util.List;
import java.util.function.Function;

public class ParserUtils {

    public static List<Integer> toInts(List<String> lines) {
        return lines.stream()
                .filter(s -> !s.isBlank())
                .map(Integer::parseInt)
                .toList();
    }

    public static <T> List<T> map(List<String> lines, Function<String, T> fn) {
        return lines.stream()
                .filter(s -> !s.isBlank())
                .map(fn)
                .toList();
    }

    public static List<List<Integer>> gridOfInts(List<String> lines) {
        return lines.stream()
                .map(line -> line.chars().map(c -> c - '0').boxed().toList())
                .toList();
    }

    public static List<List<String>> gridOfStrings(List<String> lines) {
        return lines.stream()
                .map(line -> line.chars().mapToObj(c -> String.valueOf((char) c)).toList())
                .toList();
    }
}
