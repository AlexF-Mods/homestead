package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.core.SofaBoxes;
import io.github.alexf6.homestead.core.SofaShapeCalculator;
import io.github.alexf6.homestead.core.SofaShapeCalculator.Direction2D;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Sofá modular: se orienta como la silla y se une a los sofás vecinos formando filas y esquinas.
 * La forma de cada pieza la decide {@link SofaShapeCalculator}; sus cajas, {@link SofaBoxes}.
 * Cada pieza sienta a un jugador (ver {@link Seats}).
 */
public class SofaBlock extends Block {

    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<SofaShapeState> SHAPE = EnumProperty.create("shape", SofaShapeState.class);

    /** Altura del asiento sobre la base del bloque, en bloques. Pendiente de ajustar en juego. */
    private static final double SEAT_HEIGHT = 0.34;

    private static final Map<Direction, Map<SofaShapeState, VoxelShape>> SHAPES = buildShapes();

    public SofaBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH).setValue(SHAPE, SofaShapeState.SINGLE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SHAPE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection());
        return state.setValue(SHAPE, shapeAt(state, context.getLevel(), context.getClickedPos()));
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        if (direction.getAxis().isHorizontal()) {
            return state.setValue(SHAPE, shapeAt(state, level, pos));
        }
        return state;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING)).get(state.getValue(SHAPE));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        return Seats.trySit(level, pos, player, state.getValue(FACING).toYRot(), SEAT_HEIGHT);
    }

    private SofaShapeState shapeAt(BlockState state, BlockGetter level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        return SofaShapeState.of(SofaShapeCalculator.calculateShape(
                toDirection2D(facing),
                neighborFacing(level, pos.relative(facing.getOpposite())),
                neighborFacing(level, pos.relative(facing)),
                neighborFacing(level, pos.relative(facing.getCounterClockWise())),
                neighborFacing(level, pos.relative(facing.getClockWise()))));
    }

    /** Hacia dónde mira el sofá en {@code pos}, de cualquier color, o {@code null} si ahí no hay un sofá. */
    private Direction2D neighborFacing(BlockGetter level, BlockPos pos) {
        BlockState neighbor = level.getBlockState(pos);
        return neighbor.getBlock() instanceof SofaBlock ? toDirection2D(neighbor.getValue(FACING)) : null;
    }

    private static Direction2D toDirection2D(Direction direction) {
        return switch (direction) {
            case NORTH -> Direction2D.NORTH;
            case SOUTH -> Direction2D.SOUTH;
            case EAST -> Direction2D.EAST;
            case WEST -> Direction2D.WEST;
            default -> throw new IllegalArgumentException("Not a horizontal direction: " + direction);
        };
    }

    private static Map<Direction, Map<SofaShapeState, VoxelShape>> buildShapes() {
        Map<Direction, Map<SofaShapeState, VoxelShape>> shapes = new EnumMap<>(Direction.class);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Map<SofaShapeState, VoxelShape> byShape = new EnumMap<>(SofaShapeState.class);
            for (SofaShapeState state : SofaShapeState.values()) {
                byShape.put(state, BlockShapes.of(SofaBoxes.boxes(state.shape()), BlockShapes.turnsFor(facing)));
            }
            shapes.put(facing, byShape);
        }
        return shapes;
    }

    /** Los aldeanos y animales lo rodean: sin esto, un bloque que no es un cubo completo cuenta como paso libre. */
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
