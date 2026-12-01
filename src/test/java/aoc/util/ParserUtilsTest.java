package aoc.util;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ParserUtilsTest {

    @Test
    void testToInts() {
        var input = List.of("1","2","3");
        assertEquals(List.of(1,2,3), ParserUtils.toInts(input));
    }

    @Test
    void testGridOfInts() {
        var input = List.of("123","456");
        var grid = ParserUtils.gridOfInts(input);
        assertEquals(1, grid.get(0).get(0));
        assertEquals(6, grid.get(1).get(2));
    }
}
