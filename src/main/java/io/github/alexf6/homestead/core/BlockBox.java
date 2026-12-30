package io.github.alexf6.homestead.core;

/**
 * Axis-aligned box in block-pixel units (0..16 per axis), as used by block models and voxel shapes.
 * <p>
 * Zero {@code net.minecraft} dependencies.
 */
public record BlockBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {

    /**
     * Mirrors the box across the block's central plane {@code x = 8}.
     * <p>
     * Time complexity: O(1).
     */
    public BlockBox mirroredX() {
        return new BlockBox(16.0 - maxX, minY, minZ, 16.0 - minX, maxY, maxZ);
    }

    /**
     * Rotates the box around the vertical axis through the block centre, clockwise seen from above.
     * <p>
     * Time complexity: O(1).
     *
     * @param quarterTurns number of 90-degree clockwise turns; any integer, normalised modulo 4
     * @return the rotated box; {@code this} when the normalised turns are 0
     */
    public BlockBox rotatedClockwise(int quarterTurns) {
        int turns = Math.floorMod(quarterTurns, 4);
        BlockBox box = this;
        for (int i = 0; i < turns; i++) {
            // (x, z) -> (16 - z, x)
            box = new BlockBox(16.0 - box.maxZ, box.minY, box.minX, 16.0 - box.minZ, box.maxY, box.maxX);
        }
        return box;
    }
}
