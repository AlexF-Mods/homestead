package io.github.alexf6.homestead.core;

/**
 * Pure calculation engine for modular sofa shapes and corner connections.
 * <p>
 * Zero {@code net.minecraft} dependencies.
 */
public final class SofaShapeCalculator {

    public enum Direction2D {
        NORTH,
        SOUTH,
        EAST,
        WEST;

        public Direction2D getOpposite() {
            return switch (this) {
                case NORTH -> SOUTH;
                case SOUTH -> NORTH;
                case EAST -> WEST;
                case WEST -> EAST;
            };
        }

        public Direction2D rotateClockwise() {
            return switch (this) {
                case NORTH -> EAST;
                case EAST -> SOUTH;
                case SOUTH -> WEST;
                case WEST -> NORTH;
            };
        }

        public Direction2D rotateCounterClockwise() {
            return rotateClockwise().getOpposite();
        }
    }

    /**
     * Shape of one sofa piece. {@code LEFT}/{@code RIGHT} are seen by the sitter, who looks in the
     * direction of {@code facing}.
     * <ul>
     *   <li>{@code SINGLE}: back and both armrests.</li>
     *   <li>{@code STRAIGHT}: back only, neighbors on both sides.</li>
     *   <li>{@code END_LEFT}/{@code END_RIGHT}: back and the armrest on that side; the neighbor is on the other.</li>
     *   <li>{@code INNER_*}: concave corner of an L-shaped sectional. The perpendicular neighbor is in front,
     *       so the piece has a back behind it and a back wall on that side.</li>
     *   <li>{@code OUTER_*}: convex corner. The perpendicular neighbor is behind, so the piece has a back wall
     *       on that side, no back behind it, and an armrest on the free side.</li>
     * </ul>
     */
    public enum SofaShape {
        SINGLE,
        STRAIGHT,
        END_LEFT,
        END_RIGHT,
        INNER_LEFT,
        INNER_RIGHT,
        OUTER_LEFT,
        OUTER_RIGHT
    }

    private SofaShapeCalculator() {
    }

    /**
     * Determines sofa shape based on current facing direction and neighboring sofa facings.
     * <p>
     * A corner needs a perpendicular neighbor in front (inner) or behind (outer) and no same-facing
     * neighbor on the opposite side of the corner, so a piece in the middle of a row never bends.
     * Inner corners win over outer ones when both apply.
     * <p>
     * Time complexity: O(1).
     *
     * @param facing the direction the sitter looks in
     * @param backFacing facing of sofa directly behind (or null if none)
     * @param frontFacing facing of sofa directly in front (or null if none)
     * @param leftFacing facing of sofa directly to the sitter's left (or null if none)
     * @param rightFacing facing of sofa directly to the sitter's right (or null if none)
     * @return the resolved {@link SofaShape}
     */
    public static SofaShape calculateShape(
            Direction2D facing,
            Direction2D backFacing,
            Direction2D frontFacing,
            Direction2D leftFacing,
            Direction2D rightFacing
    ) {
        Direction2D leftDir = facing.rotateCounterClockwise();
        Direction2D rightDir = facing.rotateClockwise();
        boolean hasLeft = leftFacing == facing;
        boolean hasRight = rightFacing == facing;

        if (frontFacing == rightDir && !hasLeft) {
            return SofaShape.INNER_LEFT;
        }
        if (frontFacing == leftDir && !hasRight) {
            return SofaShape.INNER_RIGHT;
        }
        if (backFacing == rightDir && !hasLeft) {
            return SofaShape.OUTER_LEFT;
        }
        if (backFacing == leftDir && !hasRight) {
            return SofaShape.OUTER_RIGHT;
        }

        if (hasLeft && hasRight) {
            return SofaShape.STRAIGHT;
        }
        if (hasLeft) {
            return SofaShape.END_RIGHT;
        }
        if (hasRight) {
            return SofaShape.END_LEFT;
        }
        return SofaShape.SINGLE;
    }
}
