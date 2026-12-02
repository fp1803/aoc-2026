package aoc.days;

import aoc.util.InputReader;

public class Day02 implements DayInterface {

    private long processPartOne() {
        String input = "roygbvroygbvroygbvroygbvroygbvroygbvroygbvroygbv";
        String inputInstructions = InputReader.read("inputs/real/day02.txt").get(0);

        long maxTravel = 6L * inputInstructions.length();
        int repetitions = Math.toIntExact(maxTravel / input.length() + 1);

        input = input.repeat(repetitions);

        // we skip the red waypoint, as it is the starting point and does not count as a step.
        // from here, each character in the input represents a step forward.
        input = input.substring(1);

        long result = 0;

        for (char instruction : inputInstructions.toCharArray()) {
            int instructionIndex = input.indexOf(instruction);

            // the found position is indexed from 0, so we add 1 to get the number of steps to reach it.
            int distance = instructionIndex + 1;
            result += distance;

            input = input.substring(distance);
        }

        return result;
    }

    private long processPartTwo() {
        String colors = "roygbv";
        String inputInstructions = InputReader.read("inputs/sample/day02.txt").get(0);
        int[] remaining = new int[6];

        // build a frequency map of the instructions, so we know how many of each color we need to process.
        for (char instruction : inputInstructions.toCharArray()) {
            remaining[colors.indexOf(instruction)]++;
        }

        int current = 0; // r
        long totalDistance = 0;

        for (int used = 0; used < inputInstructions.length(); used++) {
            for (int distance = 6; distance >= 1; distance--) {
                int next = (current + distance) % 6;

                if (remaining[next] > 0) {
                    remaining[next]--;
                    current = next;
                    totalDistance += distance;
                    break;
                }
            }
        }

        return totalDistance;
    }

    public void process_first_challenge() {
        System.out.println("Result: " + processPartOne());
    }

    public void process_second_challenge() {
        System.out.println("Result: " + processPartTwo());
    }
}
