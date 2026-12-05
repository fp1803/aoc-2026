package aoc.days;

import java.util.HashSet;
import java.util.List;
import aoc.util.InputReader;

public class Day05 implements DayInterface {

    private Long processPartOne() {
        List<String> lines = InputReader.read("inputs/real/day05.txt");
        String processedLine = lines.get(0)
            .replace("[", "")
            .replace("]", "");
        HashSet<Long> uniqueResults = new HashSet<>();

        String[] operations = processedLine.split("\\s+");
        for (String op1 : operations) {
            long value1 = Long.parseLong(press("0", op1));
            uniqueResults.add(value1);

            for (String op2 : operations) {
                long value2 = Long.parseLong(press(String.valueOf(value1), op2));
                uniqueResults.add(value2);

                for (String op3 : operations) {
                    long value3 = Long.parseLong(press(String.valueOf(value2), op3));
                    uniqueResults.add(value3);
                }
            }
        }

        return uniqueResults.stream().mapToLong(Long::longValue).sum();
    }

    private String press(String currentValue, String operation) {
        String result = null;
        if (operation.length() == 1 && Character.isDigit(operation.charAt(0))) {
            if (currentValue.equals("0")) {
                result = operation;
            } else {
                result = currentValue + operation;
            }
        } else
        if (operation.contains("->")) {
            String[] parts = operation.trim().split("->");
            result = currentValue.replace(parts[0], parts[1]);
        } else if (operation.startsWith("*")) {
            String[] parts = operation.trim().split("");
            int multiplier = Integer.parseInt(parts[1]);
            int currentIntValue = Integer.parseInt(currentValue);

            result = String.valueOf(currentIntValue * multiplier);
        } else if (operation.startsWith("/")) {
            String[] parts = operation.trim().split("");
            int divisor = Integer.parseInt(parts[1]);
            int currentIntValue = Integer.parseInt(currentValue);

            result = String.valueOf(currentIntValue / divisor);
        } else if ("oct".equals(operation)) {
            result = Integer.toOctalString(Integer.parseInt(currentValue)).toString();
        } else if ("bksp".equals(operation)) {
            result = currentValue.substring(0, currentValue.length() - 1);
        }

        if (result == null || result.isEmpty()) {
            return "0";
        }
        
        return result;
    }

    private long processPartTwo() {
        List<String> lines = InputReader.read("inputs/real/day05.txt");
        String processedLine = lines.get(0)
                .replace("[", "")
                .replace("]", "");
        HashSet<Long> uniqueResults = new HashSet<>();
        final String[] operations = processedLine.split("\\s+");
        visit("0", operations, uniqueResults);

        return uniqueResults.stream().mapToLong(Long::longValue).sum();
    }

    private void visit(final String value, final String[] operations, HashSet<Long> uniqueResults) {
        long state = Long.parseLong(value);
        if (!uniqueResults.add(state)) {
            return;
        }

        for (String operation : operations) {
            String newValue = press(value, operation);

            if (newValue.length() > 4) {
                newValue = value;
            }

            visit(newValue, operations, uniqueResults);
        }
    }

    public void process_first_challenge() {
        System.out.println("Result: " + processPartOne());
    }

    public void process_second_challenge() {
        System.out.println("Result: " + processPartTwo());
    }
}
