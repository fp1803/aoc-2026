package aoc.days;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import aoc.util.InputReader;
import aoc.util.days.Point2D;

public class Day07 implements DayInterface {
    public void process_first_challenge() {
        process("sample", "SHOVEL");
        process("real", "SHOVEL");
    }

    private void process(String input, String startingPoint) {
        List<String> lines = InputReader.read("inputs/" + input + "/day07.txt");
        Map<String, List<RelativePoint>> points = parsePoints(lines);
        Map<String, Point2D> coordinates = new HashMap<>();
        points.forEach((id, rules) -> {
            for (RelativePoint rule : rules) {
                if (rule instanceof AbsolutePoint absolute) {
                    coordinates.put(id, absolute.coordinates());
                    break;
                }
            }
        });

        Point2D target = resolve(startingPoint, points, coordinates, new HashSet<>());
        if (target == null) {
            target = resolveFromEquations(startingPoint, points);
        }
        if (target == null) {
            throw new IllegalStateException("Cannot resolve " + startingPoint + " in the " + input + " input");
        }
        System.out.printf("%s (%s) = %d,%d%n", startingPoint, input, target.getX(), target.getY());
    }

    private Point2D resolveFromEquations(String target, Map<String, List<RelativePoint>> points) {
        Set<String> ids = new HashSet<>(points.keySet());
        for (List<RelativePoint> rules : points.values()) {
            for (RelativePoint rule : rules) {
                switch (rule) {
                    case AbsolutePoint ignored -> { }
                    case OffsetPoint offset -> ids.add(offset.target());
                    case BetweenPoint between -> {
                        ids.add(between.firstTarget());
                        ids.add(between.secondTarget());
                    }
                }
            }
        }
        if (!ids.remove(target)) {
            return null;
        }

        Map<String, Integer> columns = new HashMap<>();
        for (String id : ids.stream().sorted().toList()) {
            columns.put(id, columns.size());
        }
        // Eliminate every other variable first so a pivot in the last column fixes the target.
        int targetColumn = columns.size();
        columns.put(target, targetColumn);
        int xColumn = columns.size();
        int yColumn = xColumn + 1;
        List<double[]> equations = new ArrayList<>();
        points.forEach((id, rules) -> {
            for (RelativePoint rule : rules) {
                double[] row = new double[yColumn + 1];
                int column = columns.get(id);
                row[column] = 1;
                switch (rule) {
                    case AbsolutePoint absolute -> {
                        row[xColumn] = absolute.coordinates().getX();
                        row[yColumn] = absolute.coordinates().getY();
                    }
                    case OffsetPoint offset -> {
                        row[columns.get(offset.target())] -= 1;
                        row[xColumn] = offset.offset().getX();
                        row[yColumn] = offset.offset().getY();
                    }
                    case BetweenPoint between -> {
                        row[column] = 2;
                        row[columns.get(between.firstTarget())] -= 1;
                        row[columns.get(between.secondTarget())] -= 1;
                    }
                }
                equations.add(row);
            }
        });

        double tolerance = 1e-9;
        int pivotRow = 0;
        Point2D result = null;
        for (int column = 0; column <= targetColumn; column++) {
            int bestRow = pivotRow;
            double bestMagnitude = tolerance;
            for (int row = pivotRow; row < equations.size(); row++) {
                double magnitude = Math.abs(equations.get(row)[column]);
                if (magnitude > bestMagnitude) {
                    bestRow = row;
                    bestMagnitude = magnitude;
                }
            }
            if (bestMagnitude == tolerance) {
                continue;
            }
            double[] pivot = equations.get(bestRow);
            equations.set(bestRow, equations.get(pivotRow));
            equations.set(pivotRow++, pivot);
            for (int row = pivotRow; row < equations.size(); row++) {
                double[] equation = equations.get(row);
                double factor = equation[column] / pivot[column];
                if (factor != 0) {
                    equation[column] = 0;
                    for (int entry = column + 1; entry <= yColumn; entry++) {
                        equation[entry] -= factor * pivot[entry];
                    }
                }
            }
            if (column == targetColumn) {
                result = new Point2D(Math.toIntExact(Math.round(pivot[xColumn] / pivot[column])),
                        Math.toIntExact(Math.round(pivot[yColumn] / pivot[column])));
            }
        }
        for (int row = pivotRow; row < equations.size(); row++) {
            double[] equation = equations.get(row);
            if (Math.abs(equation[xColumn]) > tolerance || Math.abs(equation[yColumn]) > tolerance) {
                throw new IllegalStateException("Conflicting coordinate clues while resolving " + target);
            }
        }
        return result;
    }

    private Point2D resolve(String id, Map<String, List<RelativePoint>> points,
            Map<String, Point2D> coordinates, Set<String> resolving) {
        Point2D known = coordinates.get(id);
        if (known != null) {
            return known;
        }
        if (!resolving.add(id)) {
            return null;
        }

        try {
            for (RelativePoint rule : points.getOrDefault(id, List.of())) {
                Point2D result = switch (rule) {
                    case AbsolutePoint absolute -> absolute.coordinates();
                    case OffsetPoint offset -> {
                        Point2D target = resolve(offset.target(), points, coordinates, resolving);
                        yield target == null ? null : new Point2D(
                                target.getX() + offset.offset().getX(),
                                target.getY() + offset.offset().getY());
                    }
                    case BetweenPoint between -> {
                        Point2D first = resolve(between.firstTarget(), points, coordinates, resolving);
                        Point2D second = resolve(between.secondTarget(), points, coordinates, resolving);
                        yield first == null || second == null ? null : new Point2D(
                                (int) (((long) first.getX() + second.getX()) / 2),
                                (int) (((long) first.getY() + second.getY()) / 2));
                    }
                };
                if (result != null) {
                    coordinates.put(id, result);
                    return result;
                }
            }
            return null;
        } finally {
            resolving.remove(id);
        }
    }

    private Map<String, List<RelativePoint>> parsePoints(List<String> lines) {
        Map<String, List<RelativePoint>> points = new HashMap<>();

        for (String line : lines) {
            String[] parts = line.split(" is ", 2);
            String id = parts[0].trim();
            String location = parts[1].trim();

            RelativePoint point;
            if (location.startsWith("at ")) {
                point = new AbsolutePoint(parseCoordinates(location.substring("at ".length())));
            } else if (location.startsWith("between ")) {
                String[] targets = location.substring("between ".length()).split(" and ", 2);
                point = new BetweenPoint(targets[0].trim(), targets[1].trim());
            } else if (location.contains(" from ")) {
                String[] offsetAndTarget = location.split(" from ", 2);
                point = new OffsetPoint(parseCoordinates(offsetAndTarget[0]), offsetAndTarget[1].trim());
            } else {
                continue;
            }
            points.computeIfAbsent(id, key -> new ArrayList<>()).add(point);
        }
        return points;
    }

    private Point2D parseCoordinates(String coordinates) {
        String[] parts = coordinates.split(",", 2);
        return new Point2D(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()));
    }

    private sealed interface RelativePoint permits AbsolutePoint, OffsetPoint, BetweenPoint {
    }

    private record AbsolutePoint(Point2D coordinates) implements RelativePoint {
    }

    private record OffsetPoint(Point2D offset, String target) implements RelativePoint {
    }

    private record BetweenPoint(String firstTarget, String secondTarget) implements RelativePoint {
    }

    public void process_second_challenge() {
        // process("sample", "X");
        process("real", "X");
    }
}
