package aoc.util.days;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class DirectionStep {

    private char direction;
    private int steps;

    public DirectionStep(char direction, int steps) {
        this.direction = direction;
        this.steps = steps;
    }

    @Override
    public String toString() {
        return "Direction: " + direction + ", Steps: " + steps;
    }
}
