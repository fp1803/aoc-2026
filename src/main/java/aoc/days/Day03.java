package aoc.days;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import aoc.util.InputReader;
import aoc.util.ParserUtils;
import aoc.util.days.Point2D;

public class Day03 implements DayInterface {

    private long processPartOne() {
        List<List<String>> grid = ParserUtils.gridOfStrings(InputReader.read("inputs/real/day03.txt"));
        long count = 0;
        int rows = grid.size();
        int cols = grid.get(0).size();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (!grid.get(r).get(c).equals("#")) {
                    continue;
                }

                for (int side = 1; r + side < rows && c + side < cols; side++) {

                    if (grid.get(r).get(c + side).equals("#")
                            && grid.get(r + side).get(c).equals("#")
                            && grid.get(r + side).get(c + side).equals("#")) {
                        count++;
                    }
                }
            }
        }

        return count;
    }

    private long processPartTwo() {
        List<List<String>> grid = ParserUtils.gridOfStrings(InputReader.read("inputs/real/day03.txt"));
        List<Point2D> trees = new ArrayList<>();
        Set<Point2D> treeSet = new HashSet<>();

        // collect all positions that contain trees.
        for (int row = 0; row < grid.size(); row++) {
            for (int col = 0; col < grid.get(row).size(); col++) {
                if (grid.get(row).get(col).equals("#")) {
                    Point2D point = new Point2D(row, col);
                    trees.add(point);
                    treeSet.add(point);
                }
            }
        }

        long found = 0;

        // each pair of trees is treated as a possible side.
        for (int i = 0; i < trees.size(); i++) {
            Point2D a = trees.get(i);

            for (int j = i + 1; j < trees.size(); j++) {
                Point2D b = trees.get(j);

                int dr = b.getX() - a.getX();
                int dc = b.getY() - a.getY();

                // rotate side with +90° and verify the other two corners.
                Point2D c1 = new Point2D(a.getX() - dc, a.getY() + dr);
                Point2D d1 = new Point2D(b.getX() - dc, b.getY() + dr);

                if (treeSet.contains(c1) && treeSet.contains(d1)) {
                    found++;
                }

                // rotate side with -90° and verify the other side.
                Point2D c2 = new Point2D(a.getX() + dc, a.getY() - dr);
                Point2D d2 = new Point2D(b.getX() + dc, b.getY() - dr);

                if (treeSet.contains(c2) && treeSet.contains(d2)) {
                    found++;
                }
            }
        }  

        // each square is found once for each of the four sides.
        return found / 4;
    }

    public void process_first_challenge() {
        System.out.println("Result: " + processPartOne());
    }

    public void process_second_challenge() {
        System.out.println("Result: " + processPartTwo());
    }
}
