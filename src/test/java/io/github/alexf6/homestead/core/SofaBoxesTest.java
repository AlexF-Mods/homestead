package io.github.alexf6.homestead.core;

import io.github.alexf6.homestead.core.SofaShapeCalculator.SofaShape;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SofaBoxesTest {

    @Test
    @DisplayName("Every shape starts with the base and stays inside the block")
    void everyShapeIsInsideTheBlock() {
        for (SofaShape shape : SofaShape.values()) {
            List<BlockBox> boxes = SofaBoxes.boxes(shape);
            assertEquals(SofaBoxes.BASE, boxes.get(0), shape.name());
            for (BlockBox b : boxes) {
                assertTrue(b.minX() >= 0 && b.maxX() <= 16 && b.minY() >= 0 && b.maxY() <= 16
                        && b.minZ() >= 0 && b.maxZ() <= 16, shape + " has a box outside the block");
                assertTrue(b.minX() < b.maxX() && b.minY() < b.maxY() && b.minZ() < b.maxZ(), shape + " has an empty box");
            }
        }
    }

    @Test
    @DisplayName("Left and right shapes are mirror images of each other")
    void leftRightAreMirrors() {
        assertMirrors(SofaShape.END_LEFT, SofaShape.END_RIGHT);
        assertMirrors(SofaShape.INNER_LEFT, SofaShape.INNER_RIGHT);
        assertMirrors(SofaShape.OUTER_LEFT, SofaShape.OUTER_RIGHT);
    }

    private static void assertMirrors(SofaShape left, SofaShape right) {
        Set<BlockBox> mirrored = new HashSet<>();
        SofaBoxes.boxes(left).forEach(b -> mirrored.add(b.mirroredX()));
        assertEquals(mirrored, new HashSet<>(SofaBoxes.boxes(right)), left + " vs " + right);
    }

    @Test
    @DisplayName("Back, armrests and walls only appear where the shape needs them")
    void pieceCounts() {
        assertEquals(4, SofaBoxes.boxes(SofaShape.SINGLE).size());
        assertEquals(List.of(SofaBoxes.BASE, SofaBoxes.BACK), SofaBoxes.boxes(SofaShape.STRAIGHT));
        assertFalse(SofaBoxes.boxes(SofaShape.OUTER_LEFT).contains(SofaBoxes.BACK));
        assertTrue(SofaBoxes.boxes(SofaShape.INNER_LEFT).contains(SofaBoxes.BACK));
    }

    @Test
    @DisplayName("Mirroring twice returns the original box")
    void mirrorIsInvolution() {
        BlockBox b = new BlockBox(1, 2, 3, 5, 6, 7);
        assertEquals(b, b.mirroredX().mirroredX());
        assertEquals(new BlockBox(11, 2, 3, 15, 6, 7), b.mirroredX());
    }
}
