package aoc.util.days;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class Point {
    private int x;
    private int y;
    private int z;

    private int index;
}
