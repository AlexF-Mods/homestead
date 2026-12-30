package io.github.alexf6.homestead.core;

import io.github.alexf6.homestead.core.SofaShapeCalculator.SofaShape;
import java.util.ArrayList;
import java.util.List;

/**
 * Boxes (block-pixel units, 0..16) of each sofa shape, for a sofa whose sitter looks north: the back
 * is on the south side, the sitter's left is west. Callers rotate them with
 * {@link BlockBox#rotatedClockwise(int)}.
 * <p>
 * Zero {@code net.minecraft} dependencies.
 */
public final class SofaBoxes {

    public static final BlockBox BASE = new BlockBox(0, 0, 0, 16, 8, 16);
    public static final BlockBox BACK = new BlockBox(0, 8, 12, 16, 16, 16);
    public static final BlockBox ARM_LEFT = new BlockBox(0, 8, 0, 3, 13, 16);
    public static final BlockBox ARM_RIGHT = new BlockBox(13, 8, 0, 16, 13, 16);
    public static final BlockBox WALL_LEFT = new BlockBox(0, 8, 0, 4, 16, 16);
    public static final BlockBox WALL_RIGHT = new BlockBox(12, 8, 0, 16, 16, 16);

    private SofaBoxes() {
    }

    /**
     * Time complexity: O(1).
     *
     * @param shape the sofa shape
     * @return the base followed by the pieces that make up {@code shape}
     */
    public static List<BlockBox> boxes(SofaShape shape) {
        List<BlockBox> boxes = new ArrayList<>(4);
        boxes.add(BASE);
        switch (shape) {
            case SINGLE -> boxes.addAll(List.of(BACK, ARM_LEFT, ARM_RIGHT));
            case STRAIGHT -> boxes.add(BACK);
            case END_LEFT -> boxes.addAll(List.of(BACK, ARM_LEFT));
            case END_RIGHT -> boxes.addAll(List.of(BACK, ARM_RIGHT));
            case INNER_LEFT -> boxes.addAll(List.of(BACK, WALL_LEFT));
            case INNER_RIGHT -> boxes.addAll(List.of(BACK, WALL_RIGHT));
            case OUTER_LEFT -> boxes.addAll(List.of(WALL_LEFT, ARM_RIGHT));
            case OUTER_RIGHT -> boxes.addAll(List.of(WALL_RIGHT, ARM_LEFT));
        }
        return boxes;
    }
}
