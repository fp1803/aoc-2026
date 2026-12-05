package aoc.days;

import java.util.List;

import aoc.util.InputReader;

public class Day04 implements DayInterface {

    private long processPartOne() {
        List<String> lines = InputReader.read("inputs/real/day04.txt");
        int count = 0;

        for (String line : lines) {
            count += calculateBarcodeLength(line);
        }

        return count;
    }

    private int calculateBarcodeLength(String barcode) {
        int length = barcode.length();
            
        // testing all periods/lengths; the first valid one is the minimum.
        for (int period = 1; period <= length; period++) {
            char[] required = new char[period];
            boolean valid = true;

            for (int i = 0; i < length; i++) {
                char color = barcode.charAt(i);

                if (color == '?') {
                    continue;
                }

                int slot = i % period;

                if (required[slot] == '\0') {
                    required[slot] = color;
                } else if (required[slot] != color) {
                    valid = false;
                    break;
                }
            }

            if (valid) {
                return period;
            }
        }

        return 0;
    }

    private long processPartTwo() {
        List<String> lines = InputReader.read("inputs/real/day04.txt");
        // read the file as a single string, ignoring the new line characters
        StringBuilder content = new StringBuilder();
        for (String line : lines) {
            content.append(line);
        }

        return calculateBarcodeLength(content.toString());
    }

    public void process_first_challenge() {
        System.out.println("Result: " + processPartOne());
    }

    public void process_second_challenge() {
        System.out.println("Result: " + processPartTwo());
    }
}
