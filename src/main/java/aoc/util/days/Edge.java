package aoc.util.days;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class Edge implements Comparable<Edge> {
    private int p1;
    private int p2;
    private double dist;
    private Point point1;
    private Point point2;

    public int compareTo(Edge other) {
        return Double.compare(this.dist, other.dist);
    }
}