package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.core.TableConnectionCalculator;
import io.github.alexf6.homestead.core.TableShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mesa que se conecta con las mesas vecinas en los cuatro puntos cardinales. Solo conserva las
 * patas de las esquinas que quedan al descubierto; qué patas son lo decide
 * {@link TableConnectionCalculator} y sus cajas, {@link TableShape}.
 * <p>
 * Las cuatro conexiones son propiedades del estado, así que el blockstate puede elegir las patas
 * sin lógica en el cliente.
 */
public class TableBlock extends Block {

    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;

    /** Una forma por combinación de conexiones; el índice lo da {@link #shapeIndex}. */
    private static final VoxelShape[] SHAPES = buildShapes();

    public TableBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        BlockState state = defaultBlockState();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            state = state.setValue(property(direction),
                    isTable(context.getLevel().getBlockState(pos.relative(direction))));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        if (direction.getAxis().isHorizontal()) {
            return state.setValue(property(direction), isTable(neighborState));
        }
        return state;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[shapeIndex(state.getValue(NORTH), state.getValue(EAST),
                state.getValue(SOUTH), state.getValue(WEST))];
    }

    private static BooleanProperty property(Direction direction) {
        return switch (direction) {
            case NORTH -> NORTH;
            case EAST -> EAST;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            default -> throw new IllegalArgumentException("Not a horizontal direction: " + direction);
        };
    }

    private static int shapeIndex(boolean north, boolean east, boolean south, boolean west) {
        return (north ? 1 : 0) | (east ? 2 : 0) | (south ? 4 : 0) | (west ? 8 : 0);
    }

    /** Las mesas de distinta madera también se conectan entre sí. */
    private static boolean isTable(BlockState state) {
        return state.getBlock() instanceof TableBlock;
    }

    private static VoxelShape[] buildShapes() {
        VoxelShape[] shapes = new VoxelShape[16];
        for (int bits = 0; bits < shapes.length; bits++) {
            boolean north = (bits & 1) != 0;
            boolean east = (bits & 2) != 0;
            boolean south = (bits & 4) != 0;
            boolean west = (bits & 8) != 0;
            shapes[shapeIndex(north, east, south, west)] = BlockShapes.of(
                    TableShape.boxes(TableConnectionCalculator.calculateCardinal(north, south, east, west)), 0);
        }
        return shapes;
    }

    /** Los aldeanos y animales lo rodean: sin esto, un bloque que no es un cubo completo cuenta como paso libre. */
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
