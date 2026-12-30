package io.github.alexf6.homestead.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.github.alexf6.homestead.core.SofaShapeCalculator.*;
import static org.junit.jupiter.api.Assertions.*;

/** Sitter looks NORTH in every case: left is WEST, right is EAST, front is north, back is south. */
class SofaShapeCalculatorTest {

    private static final Direction2D N = Direction2D.NORTH;
    private static final Direction2D E = Direction2D.EAST;
    private static final Direction2D W = Direction2D.WEST;

    @Test
    @DisplayName("Single sofa when there are no neighbors")
    void single() {
        assertEquals(SofaShape.SINGLE, calculateShape(N, null, null, null, null));
    }

    @Test
    @DisplayName("Straight sofa has same-facing neighbors on both sides")
    void straight() {
        assertEquals(SofaShape.STRAIGHT, calculateShape(N, null, null, N, N));
    }

    @Test
    @DisplayName("Only a left neighbor makes the right end, and the other way round")
    void ends() {
        assertEquals(SofaShape.END_RIGHT, calculateShape(N, null, null, N, null));
        assertEquals(SofaShape.END_LEFT, calculateShape(N, null, null, null, N));
    }

    @Test
    @DisplayName("Neighbors that face another way do not connect")
    void differentFacingDoesNotConnect() {
        assertEquals(SofaShape.SINGLE, calculateShape(N, null, null, E, W));
    }

    @Test
    @DisplayName("Perpendicular neighbor in front makes an inner corner on the side it faces from")
    void innerCorners() {
        // front neighbor looks EAST: its back is on the WEST, the sitter's left
        assertEquals(SofaShape.INNER_LEFT, calculateShape(N, null, E, null, null));
        assertEquals(SofaShape.INNER_RIGHT, calculateShape(N, null, W, null, null));
    }

    @Test
    @DisplayName("Perpendicular neighbor behind makes an outer corner")
    void outerCorners() {
        assertEquals(SofaShape.OUTER_LEFT, calculateShape(N, E, null, null, null));
        assertEquals(SofaShape.OUTER_RIGHT, calculateShape(N, W, null, null, null));
    }

    @Test
    @DisplayName("A piece in the middle of a row does not turn into a corner")
    void middleOfRowNeverBends() {
        assertEquals(SofaShape.STRAIGHT, calculateShape(N, null, E, N, N));
        assertEquals(SofaShape.STRAIGHT, calculateShape(N, E, null, N, N));
    }

    @Test
    @DisplayName("A same-facing neighbor on the opposite side of the corner blocks it, but keeps the row end")
    void oppositeSideNeighborBlocksCorner() {
        // front neighbor looks EAST (wall on the left) but the left side already continues the row
        assertEquals(SofaShape.END_RIGHT, calculateShape(N, null, E, N, null));
        // same neighbor with the row continuing on the right side only does not block the left corner
        assertEquals(SofaShape.INNER_LEFT, calculateShape(N, null, E, null, N));
    }

    @Test
    @DisplayName("Inner corner wins over outer corner")
    void innerBeatsOuter() {
        assertEquals(SofaShape.INNER_LEFT, calculateShape(N, W, E, null, null));
    }

    @Test
    @DisplayName("A neighbor with the same or the opposite facing in front or behind is not a corner")
    void parallelNeighborsInFrontOrBehind() {
        assertEquals(SofaShape.SINGLE, calculateShape(N, N, N, null, null));
        assertEquals(SofaShape.SINGLE, calculateShape(N, Direction2D.SOUTH, Direction2D.SOUTH, null, null));
    }

    @Test
    @DisplayName("Rotations are consistent and cyclic")
    void rotationsAreConsistent() {
        for (Direction2D d : Direction2D.values()) {
            assertEquals(d, d.rotateClockwise().rotateCounterClockwise());
            assertEquals(d.getOpposite(), d.rotateClockwise().rotateClockwise());
            assertEquals(d, d.rotateClockwise().rotateClockwise().rotateClockwise().rotateClockwise());
        }
        assertEquals(W, N.rotateCounterClockwise());
    }

    @Test
    @DisplayName("Shapes are the same in every orientation")
    void rotationInvariant() {
        Direction2D d = Direction2D.SOUTH;
        assertEquals(SofaShape.INNER_LEFT,
                calculateShape(d, null, d.rotateClockwise(), null, null));
        assertEquals(SofaShape.OUTER_RIGHT,
                calculateShape(d, d.rotateCounterClockwise(), null, null, null));
    }
}
