package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.core.CurtainBoxes;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Cortina: un paño pegado al lado del bloque opuesto a quien la coloca. Al usarla se abre o se cierra, y
 * con ella las cortinas apiladas encima y debajo que miran igual, hasta {@link #MAX_COLUMN} en cada
 * dirección para acotar el trabajo. No tiene colisión: se atraviesa.
 */
public class CurtainBlock extends Block {

    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    /** Cortinas que se arrastran como máximo por encima y por debajo de la pulsada. */
    private static final int MAX_COLUMN = 16;

    private static final Map<Direction, VoxelShape[]> SHAPES = buildShapes();

    public CurtainBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING))[state.getValue(OPEN) ? 1 : 0];
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        boolean open = !state.getValue(OPEN);
        level.setBlock(pos, state.setValue(OPEN, open), Block.UPDATE_ALL);
        for (Direction vertical : new Direction[]{Direction.UP, Direction.DOWN}) {
            BlockPos next = pos;
            for (int i = 0; i < MAX_COLUMN; i++) {
                next = next.relative(vertical);
                BlockState neighbor = level.getBlockState(next);
                if (!(neighbor.getBlock() instanceof CurtainBlock) || neighbor.getValue(FACING) != state.getValue(FACING)) {
                    break;
                }
                level.setBlock(next, neighbor.setValue(OPEN, open), Block.UPDATE_ALL);
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static Map<Direction, VoxelShape[]> buildShapes() {
        Map<Direction, VoxelShape[]> shapes = new EnumMap<>(Direction.class);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            // la base pega el paño al lado sur; mirando al norte no hay giro
            int turns = BlockShapes.turnsFor(facing);
            shapes.put(facing, new VoxelShape[]{
                    BlockShapes.of(CurtainBoxes.boxes(false), turns),
                    BlockShapes.of(CurtainBoxes.boxes(true), turns)});
        }
        return shapes;
    }
}
