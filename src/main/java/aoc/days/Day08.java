package aoc.days;

import java.util.List;

import aoc.util.InputReader;

public class Day08 implements DayInterface {
    
    private String process(String input) {
        List<String> lines = InputReader.read("inputs/" + input + "/day08.txt");
        final String seed = readValue(lines.get(0), "Seed:");
        final int passStartIndex = Integer.parseInt(readValue(lines.get(1), "Password start:"));
        final int passLength = Integer.parseInt(readValue(lines.get(2), "Password length:"));
        final int start = passStartIndex - 1;
        final int end = start + passLength;

        String extendedString = seed;
        int step = 1;
        while (extendedString.length() < end) {
            extendedString = extendPasswordString(extendedString, step);
            step++;
        }

        return extendedString.substring(start, end);
    }

    private String readValue(String line, String label) {
        if (!line.startsWith(label)) {
            throw new IllegalArgumentException("Expected " + label + " at the start of " + line);
        }
        return line.substring(label.length()).trim();
    }

    private String extendPasswordString(String input, int step) {
        String additionString = new StringBuilder(input.substring(step - 1, 2 * step - 1)).reverse().toString();

        return input + additionString;
    }

    private String process_part2(String input) {
        List<String> lines = InputReader.read("inputs/" + input + "/day08.txt");
        final String seed = readValue(lines.get(0), "Seed:");
        final long passStartIndex = Long.parseLong(readValue(lines.get(1), "Password start:"));
        final long passLength = Long.parseLong(readValue(lines.get(2), "Password length:"));
        final long startIndex = 100000000000000L + passStartIndex - 1;

        return extractPassword(seed, startIndex, passLength);
    }

    private String extractPassword(String seed, long startIndex, long passwordLength) {
        long endExclusive = Math.addExact(startIndex, passwordLength);
        long finalStep = findFinalStep(seed.length(), endExclusive);

        StringBuilder password = new StringBuilder();

        for (long index = startIndex; index < endExclusive; index++) {
            password.append(charAtAfterSteps(seed, index, finalStep));
        }

        return password.toString();
    }

    private long findFinalStep(int seedLength, long requiredLength) {
        long currentLength = seedLength;
        long step = 0;

        while (currentLength < requiredLength) {
            step++;
            currentLength += step;
        }

        return step;
    }

    private long calculateStringLengthAfterStep(int seedLength, long steps) {
        return seedLength + steps * (steps + 1) / 2;
    }

    private char charAtAfterSteps(String seed, long index, long finalStep) {
        long position = index;

        for (long step = finalStep; step > 0; step--) {
            long previousLength = calculateStringLengthAfterStep(seed.length(), step - 1);

            if (position >= previousLength) {
                long offsetInAppendedBlock = position - previousLength;

                // backtracking the character in the seed
                position = 2 * step - 2 - offsetInAppendedBlock;
            }
        }

        return seed.charAt(Math.toIntExact(position));
    }

    public void process_first_challenge() {
        System.out.println("Password: " + process("sample"));
        System.out.println("Password: " + process("real"));
    }

    public void process_second_challenge() {
        System.out.println("Password: " + process_part2("sample"));
        System.out.println("Password: " + process_part2("real"));
    }
}
