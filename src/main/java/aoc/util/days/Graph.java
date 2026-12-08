package aoc.util.days;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Graph {
    private Map<Vertex, List<Vertex>> adjVertices = new HashMap<>();

    public void addVertex(String label, String[] adjacentVertices) {
        Vertex vertex = getOrCreateVertex(label);
        List<Vertex> neighbors = adjVertices.get(vertex);

        for (String adjacentLabel : adjacentVertices) {
            Vertex adjacentVertex = getOrCreateVertex(adjacentLabel);
            if (!neighbors.contains(adjacentVertex)) {
                neighbors.add(adjacentVertex);
            }

            List<Vertex> reverseNeighbors = adjVertices.get(adjacentVertex);
            if (!reverseNeighbors.contains(vertex)) {
                reverseNeighbors.add(vertex);
            }
        }
    }

    private Vertex getOrCreateVertex(String label) {
        Vertex vertex = new Vertex(label);
        adjVertices.computeIfAbsent(vertex, ignored -> new ArrayList<>());
        return vertex;
    }
}