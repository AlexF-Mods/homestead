package io.github.alexf6.homestead.core;

import io.github.alexf6.homestead.core.TableConnectionCalculator.LegConfiguration;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TableShapeTest {

    @Test
    @DisplayName("Isolated table is the top plus four legs")
    void isolatedTable() {
        List<BlockBox> boxes = TableShape.boxes(TableConnectionCalculator.calculateCardinal(false, false, false, false));
        assertEquals(5, boxes.size());
        assertEquals(TableShape.TOP, boxes.get(0));
    }

    @Test
    @DisplayName("Table without legs is only the top slab")
    void noLegs() {
        List<BlockBox> boxes = TableShape.boxes(new LegConfiguration(false, false, false, false));
        assertEquals(List.of(TableShape.TOP), boxes);
    }

    @Test
    @DisplayName("Each leg flag adds exactly its own box")
    void legsMapToCorners() {
        assertEquals(List.of(TableShape.TOP, TableShape.LEG_NORTH_WEST),
                TableShape.boxes(new LegConfiguration(true, false, false, false)));
        assertEquals(List.of(TableShape.TOP, TableShape.LEG_SOUTH_EAST),
                TableShape.boxes(new LegConfiguration(false, false, false, true)));
    }

    @Test
    @DisplayName("Legs stay inside the block and under the top, for every connection combination")
    void everyCombinationStaysInsideTheBlock() {
        for (int bits = 0; bits < 16; bits++) {
            LegConfiguration legs = TableConnectionCalculator.calculateCardinal(
                    (bits & 1) != 0, (bits & 4) != 0, (bits & 2) != 0, (bits & 8) != 0);
            for (BlockBox box : TableShape.boxes(legs)) {
                assertTrue(box.minX() >= 0 && box.maxX() <= 16 && box.minZ() >= 0 && box.maxZ() <= 16);
                assertTrue(box.minY() >= 0 && box.maxY() <= 16);
            }
            assertEquals(1 + legs.totalLegs(), TableShape.boxes(legs).size());
        }
    }

    @Test
    @DisplayName("Leg tops meet the underside of the table top")
    void legsTouchTheTop() {
        assertEquals(TableShape.TOP.minY(), TableShape.LEG_NORTH_WEST.maxY());
    }
}
