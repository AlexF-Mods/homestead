package io.github.alexf6.homestead.core;

import java.util.List;

/**
 * Boxes (block-pixel units, 0..16) of a chest of drawers whose front looks north. Callers rotate them
 * with {@link BlockBox#rotatedClockwise(int)}.
 * <p>
 * Zero {@code net.minecraft} dependencies.
 */
public final class DrawerBoxes {

    public static final BlockBox TOP = new BlockBox(0, 13, 0, 16, 16, 16);
    public static final BlockBox BODY = new BlockBox(1, 3, 1, 15, 13, 15);
    public static final BlockBox LEG_NORTH_WEST = new BlockBox(1, 0, 1, 3, 3, 3);
    public static final BlockBox LEG_NORTH_EAST = new BlockBox(13, 0, 1, 15, 3, 3);
    public static final BlockBox LEG_SOUTH_WEST = new BlockBox(1, 0, 13, 3, 3, 15);
    public static final BlockBox LEG_SOUTH_EAST = new BlockBox(13, 0, 13, 15, 3, 15);

    /** Every box that makes up the drawer: top, body and the four legs. */
    public static final List<BlockBox> ALL = List.of(
            TOP, BODY, LEG_NORTH_WEST, LEG_NORTH_EAST, LEG_SOUTH_WEST, LEG_SOUTH_EAST);

    private DrawerBoxes() {
    }
}
