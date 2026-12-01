package aoc.days;

import aoc.util.InputReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day01 implements DayInterface {

    private List<Integer> processItems(final boolean reverseSort, final int resultListSize) {
        final var input = InputReader.read("inputs/real/day01.txt");
        
        HashMap<Integer, Integer> counterMap = new HashMap<>();

        for (String line : input) {
            int value = Integer.parseInt(line);
            counterMap.put(value, counterMap.getOrDefault(value, 0) + 1);
        }

        if (reverseSort) {
            return counterMap.entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                .limit(resultListSize)
                .map(Map.Entry::getKey)
                .toList();
        }

       return counterMap.entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue())
                .limit(resultListSize)
                .map(Map.Entry::getKey)
                .toList();
    }

    private Long multiplyTopThree(List<Integer> topThree) {
        return topThree.stream()
            .mapToLong(Integer::longValue)
            .reduce(1L, (a, b) -> a * b);
    }

    public void process_first_challenge() {
        List<Integer> topThree = processItems(true, 3);
        System.out.println("Result: " + multiplyTopThree(topThree));
    }

    public void process_second_challenge() {
        List<Integer> topThree = processItems(false, 3);
        System.out.println("Result: " + multiplyTopThree(topThree));
    }
}
