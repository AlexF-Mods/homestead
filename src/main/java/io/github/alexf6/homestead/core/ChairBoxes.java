package io.github.alexf6.homestead.core;

import java.util.List;

/**
 * Boxes (block-pixel units, 0..16) of a chair whose sitter looks north: the back is on the south side.
 * Callers rotate them with {@link BlockBox#rotatedClockwise(int)}.
 * <p>
 * Zero {@code net.minecraft} dependencies.
 */
public final class ChairBoxes {

    public static final BlockBox LEG_NORTH_WEST = new BlockBox(2, 0, 2, 4, 7, 4);
    public static final BlockBox LEG_NORTH_EAST = new BlockBox(12, 0, 2, 14, 7, 4);
    public static final BlockBox LEG_SOUTH_WEST = new BlockBox(2, 0, 12, 4, 7, 14);
    public static final BlockBox LEG_SOUTH_EAST = new BlockBox(12, 0, 12, 14, 7, 14);
    public static final BlockBox SEAT = new BlockBox(2, 7, 2, 14, 9, 14);
    public static final BlockBox BACK = new BlockBox(2, 9, 12, 14, 16, 14);

    public static final List<BlockBox> ALL = List.of(
            LEG_NORTH_WEST, LEG_NORTH_EAST, LEG_SOUTH_WEST, LEG_SOUTH_EAST, SEAT, BACK);

    private ChairBoxes() {
    }
}
