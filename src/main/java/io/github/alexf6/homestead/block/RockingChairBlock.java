package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.core.FurnitureBoxes;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Mecedora de mimbre: una silla con otra forma. */
public class RockingChairBlock extends ChairBlock {

    private static final Map<Direction, VoxelShape> SHAPES = BlockShapes.facings(FurnitureBoxes.ROCKING_CHAIR);

    public RockingChairBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }
}
