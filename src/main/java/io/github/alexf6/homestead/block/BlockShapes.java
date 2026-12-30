package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.core.BlockBox;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Convierte las cajas puras de {@code core/} en formas de colisión; lo comparten todos los bloques. */
final class BlockShapes {

    private BlockShapes() {
    }

    /** Giros horarios que llevan un modelo hecho mirando al norte a mirar hacia {@code facing}. */
    static int turnsFor(Direction facing) {
        return Math.floorMod(facing.get2DDataValue() - Direction.NORTH.get2DDataValue(), 4);
    }

    /** Las mismas cajas para cada lado al que puede mirar un bloque hecho mirando al norte. */
    static Map<Direction, VoxelShape> facings(List<BlockBox> boxes) {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            shapes.put(facing, of(boxes, turnsFor(facing)));
        }
        return shapes;
    }

    /** Une {@code boxes}, giradas {@code quarterTurns} cuartos de vuelta en sentido horario. */
    static VoxelShape of(List<BlockBox> boxes, int quarterTurns) {
        VoxelShape shape = Shapes.empty();
        for (BlockBox box : boxes) {
            BlockBox r = box.rotatedClockwise(quarterTurns);
            shape = Shapes.or(shape, Block.box(r.minX(), r.minY(), r.minZ(), r.maxX(), r.maxY(), r.maxZ()));
        }
        return shape;
    }
}
