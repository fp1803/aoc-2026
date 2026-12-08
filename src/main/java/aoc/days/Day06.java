package aoc.days;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import aoc.util.InputReader;

import aoc.util.days.Graph;
import aoc.util.days.Point2D;
import aoc.util.days.Vertex;

public class Day06 implements DayInterface {

    private Long processPartOne() {
        final Graph graph = buildGraph(true);
        
        return Long.parseLong(findCenter(graph).iterator().next().getLabel());
    }

    private Graph buildGraph(final boolean realInput) {
        List<String> lines = InputReader.read(realInput ? "inputs/real/day06.txt" : "inputs/sample/day06.txt");
        Graph graph = new Graph();

        for (String line : lines) {
            String[] parts = line.split("-");
            String vertexLabel = parts[0];
            String[] adjacentVertices = parts[1].split(",");
            graph.addVertex(vertexLabel, adjacentVertices);
        }

        return graph;
    }

    private Set<Vertex> findCenter(Graph graph) {
        Map<Vertex, List<Vertex>> adjacency = graph.getAdjVertices();

        Set<Vertex> frontier = new HashSet<>();
        Set<Vertex> visited = new HashSet<>();

        for (Map.Entry<Vertex, List<Vertex>> entry : adjacency.entrySet()) {
            if (entry.getValue().size() < 3) {
                frontier.add(entry.getKey());
            }
        }

        visited.addAll(frontier);

        while (true) {
            Set<Vertex> nextFrontier = new HashSet<>();

            for (Vertex vertex : frontier) {
                for (Vertex neighbor :
                        adjacency.getOrDefault(vertex, Collections.emptyList())) {
                    if (visited.add(neighbor)) {
                        nextFrontier.add(neighbor);
                    }
                }
            }

            if (nextFrontier.isEmpty()) {
                return frontier;
            }

            frontier = nextFrontier;
        }
    }

    private Point2D findCoordinatesOfTarget(Graph graph, String targetLabel, final Point2D id1Coord, final Point2D id2Coord,
            final Point2D id3Coord) {
        Map<Vertex, List<Vertex>> adj = graph.getAdjVertices();

        // in a rectangular grid, the corners are the only vertices with exactly 2 neighbors.
        List<Vertex> corners = adj.entrySet().stream()
                .filter(entry -> entry.getValue().size() == 2)
                .map(Map.Entry::getKey)
                .toList();

        if (corners.size() != 4) {
            throw new IllegalStateException("Expected 4 corners, but found " + corners.size());
        }

        // pick one corner as the origin (0, 0) in local coordinates.
        Vertex origin = corners.get(0);

        // the furthest corner from the origin is the opposite corner in the rectangle.
        Map<Vertex, Integer> verticesAndDistancesFromOrigin = bfsDistances(graph, origin);

        Vertex opposite = corners.stream()
                .max(Comparator.comparingInt(verticesAndDistancesFromOrigin::get))
                .orElseThrow();

        // the other two corners are adjacent to O.
        List<Vertex> adjacentCorners = corners.stream()
                .filter(corner -> !corner.equals(origin))
                .filter(corner -> !corner.equals(opposite))
                .toList();

        Vertex cornerAlongRows = adjacentCorners.get(0);
        Vertex cornerAlongCols = adjacentCorners.get(1);

        int heightEdges = verticesAndDistancesFromOrigin.get(cornerAlongRows);
        int widthEdges = verticesAndDistancesFromOrigin.get(cornerAlongCols);

        Map<Vertex, Integer> verticesAndDistancesFromRowsCorner = bfsDistances(graph, cornerAlongRows);
        Map<Vertex, Integer> verticesAndDistancesFromColsCorner = bfsDistances(graph, cornerAlongCols);

        // for each node we calculate the local coordinates [row, col].
        Map<Vertex, int[]> localCoordinates = new HashMap<>();

        for (Vertex vertex : adj.keySet()) {
            int distanceFromOrigin = verticesAndDistancesFromOrigin.get(vertex);
            int distanceFromRowsCorner = verticesAndDistancesFromRowsCorner.get(vertex);
            int distanceFromColsCorner = verticesAndDistancesFromColsCorner.get(vertex);

            int row = (distanceFromOrigin - distanceFromRowsCorner + heightEdges) / 2;
            int col = (distanceFromOrigin - distanceFromColsCorner + widthEdges) / 2;

            localCoordinates.put(vertex, new int[]{row, col});
        }

        // find the vertices corresponding to the known IDs and the target.
        Vertex id1 = findVertex(graph, "1");
        Vertex id2 = findVertex(graph, "2");
        Vertex id3 = findVertex(graph, "3");
        Vertex target = findVertex(graph, targetLabel);

        return alignToPuzzleCoordinates(localCoordinates, id1, id1Coord, id2, id2Coord, id3, id3Coord, target);
    }

    private Map<Vertex, Integer> bfsDistances(Graph graph, Vertex start) {
        Map<Vertex, List<Vertex>> adj = graph.getAdjVertices();
        Map<Vertex, Integer> distances = new HashMap<>();
        Queue<Vertex> queue = new ArrayDeque<>();

        distances.put(start, 0);
        queue.add(start);

        while (!queue.isEmpty()) {
            Vertex current = queue.remove();

            for (Vertex neighbor : adj.getOrDefault(current, List.of())) {
                if (!distances.containsKey(neighbor)) {
                    distances.put(neighbor, distances.get(current) + 1);
                    queue.add(neighbor);
                }
            }
        }

        return distances;
    }

    private Vertex findVertex(Graph graph, String label) {
        return graph.getAdjVertices().keySet().stream()
                .filter(vertex -> label.equals(vertex.getLabel()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "There is no vertex with label " + label));
    }

    private Point2D alignToPuzzleCoordinates(Map<Vertex, int[]> local,
            Vertex id1, Point2D known1, Vertex id2, Point2D known2,
            Vertex id3, Point2D known3, Vertex target) {

        int[] pos1 = local.get(id1);
        int[] pos2 = local.get(id2);
        int[] pos3 = local.get(id3);
        int[] targetPos = local.get(target);

        List<Point2D> solutions = new ArrayList<>();

        // The direction in which the row increases, expressed in x/y coordinates.
        int[][] rowDirections = {
                { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 }
        };

        for (int[] rowDirection : rowDirections) {
            int rowX = rowDirection[0];
            int rowY = rowDirection[1];

            // The direction of the column must be perpendicular to the row direction.
            for (int perpendicularSign : new int[] { -1, 1 }) {
                int colX = perpendicularSign * -rowY;
                int colY = perpendicularSign * rowX;

                // pick the translation such that ID 1 reaches its known position.
                int offsetX = known1.getX() - pos1[0] * rowX - pos1[1] * colX;

                int offsetY = known1.getY() - pos1[0] * rowY - pos1[1] * colY;

                Point2D transformed2 = transform(
                        pos2, rowX, rowY, colX, colY, offsetX, offsetY);

                Point2D transformed3 = transform(
                        pos3, rowX, rowY, colX, colY, offsetX, offsetY);

                if (samePoint(transformed2, known2) && samePoint(transformed3, known3)) {
                    Point2D transformedTarget = transform(targetPos, rowX, rowY, colX, colY, offsetX, offsetY);

                    if (solutions.stream()
                            .noneMatch(point -> samePoint(point, transformedTarget))) {
                        solutions.add(transformedTarget);
                    }
                }
            }
        }

        if (solutions.size() != 1) {
            throw new IllegalStateException("Expected a single transformation, but found " + solutions.size());
        }

        return solutions.get(0);
    }

    private Point2D transform(int[] position, int rowX, int rowY,
            int colX, int colY, int offsetX, int offsetY) {

        int x = offsetX + position[0] * rowX + position[1] * colX;
        int y = offsetY + position[0] * rowY + position[1] * colY;

        return new Point2D(x, y);
    }

    private boolean samePoint(Point2D a, Point2D b) {
        return a.getX() == b.getX() && a.getY() == b.getY();
    }

    private void processPartTwo(final boolean realInput, final String targetNodeId, final Point2D id1, final Point2D id2, final Point2D id3) {
        final Graph graph = buildGraph(realInput);

        final Point2D coordinatesOfTarget = findCoordinatesOfTarget(graph, targetNodeId, id1, id2, id3);
        System.out.println("Result: " + coordinatesOfTarget.getX() + "," + coordinatesOfTarget.getY());
    }

    public void process_first_challenge() {
        System.out.println("Result: " + processPartOne());
    }

    public void process_second_challenge() {
        final String sampleTargetNodeId = "7";
        final Point2D sampleId1 = new Point2D(11, 20);
        final Point2D sampleId2 = new Point2D(10, 22);
        final Point2D sampleId3 = new Point2D(12, 20);
        processPartTwo(false, sampleTargetNodeId, sampleId1, sampleId2, sampleId3);

        final String realTargetNodeId = "2026";
        final Point2D realId1 = new Point2D(47, 30);
        final Point2D realId2 = new Point2D(29, 59);
        final Point2D realId3 = new Point2D(56, 35);
        processPartTwo(true,realTargetNodeId, realId1, realId2, realId3);
    }
}
