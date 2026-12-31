package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.core.TableConnectionCalculator;
import io.github.alexf6.homestead.core.TableConnectionCalculator.LegConfiguration;
import io.github.alexf6.homestead.core.TableShape;
import java.util.function.Function;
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
 * patas de las esquinas que quedan al descubierto, también las interiores; qué patas son lo decide
 * {@link TableConnectionCalculator} y sus cajas, {@link TableShape}.
 * <p>
 * Las conexiones y las esquinas interiores son propiedades del estado, así que el blockstate puede elegir las patas
 * sin lógica en el cliente.
 */
public class TableBlock extends Block {

    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;

    /** Pata en una esquina interior: hay mesa a ambos lados, pero no en la diagonal (formas en L, T o cruz). */
    public static final BooleanProperty INNER_NORTH_WEST = BooleanProperty.create("inner_north_west");
    public static final BooleanProperty INNER_NORTH_EAST = BooleanProperty.create("inner_north_east");
    public static final BooleanProperty INNER_SOUTH_WEST = BooleanProperty.create("inner_south_west");
    public static final BooleanProperty INNER_SOUTH_EAST = BooleanProperty.create("inner_south_east");

    /** Una forma por combinación de patas; el índice lo da {@link #shapeIndex}. */
    private static final VoxelShape[] SHAPES = buildShapes();

    public TableBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false)
                .setValue(INNER_NORTH_WEST, false).setValue(INNER_NORTH_EAST, false)
                .setValue(INNER_SOUTH_WEST, false).setValue(INNER_SOUTH_EAST, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST,
                INNER_NORTH_WEST, INNER_NORTH_EAST, INNER_SOUTH_WEST, INNER_SOUTH_EAST);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        return connect(defaultBlockState(), direction -> context.getLevel().getBlockState(pos.relative(direction)));
    }

    /**
     * Las diagonales no avisan de sus cambios, pero una mesa que aparece o desaparece en la diagonal cambia las
     * conexiones de las dos mesas intermedias, y ese cambio sí llega aquí.
     */
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        if (direction.getAxis().isHorizontal()) {
            return connect(state, side -> side == direction ? neighborState : level.getBlockState(pos.relative(side)));
        }
        return state;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[shapeIndex(TableConnectionCalculator.calculateWithDiagonals(
                state.getValue(NORTH), state.getValue(SOUTH), state.getValue(EAST), state.getValue(WEST),
                !state.getValue(INNER_NORTH_WEST), !state.getValue(INNER_NORTH_EAST),
                !state.getValue(INNER_SOUTH_WEST), !state.getValue(INNER_SOUTH_EAST)))];
    }

    /** Calcula las ocho propiedades a partir de las cuatro vecinas; cada una ya sabe si tiene mesa a sus lados. */
    private static BlockState connect(BlockState state, Function<Direction, BlockState> neighbors) {
        BlockState north = neighbors.apply(Direction.NORTH);
        BlockState south = neighbors.apply(Direction.SOUTH);
        boolean n = isTable(north);
        boolean s = isTable(south);
        boolean e = isTable(neighbors.apply(Direction.EAST));
        boolean w = isTable(neighbors.apply(Direction.WEST));
        return state.setValue(NORTH, n).setValue(SOUTH, s).setValue(EAST, e).setValue(WEST, w)
                .setValue(INNER_NORTH_WEST, TableConnectionCalculator.innerCorner(n, w, n && north.getValue(WEST)))
                .setValue(INNER_NORTH_EAST, TableConnectionCalculator.innerCorner(n, e, n && north.getValue(EAST)))
                .setValue(INNER_SOUTH_WEST, TableConnectionCalculator.innerCorner(s, w, s && south.getValue(WEST)))
                .setValue(INNER_SOUTH_EAST, TableConnectionCalculator.innerCorner(s, e, s && south.getValue(EAST)));
    }

    /** Las mesas de distinta madera también se conectan entre sí. */
    private static boolean isTable(BlockState state) {
        return state.getBlock() instanceof TableBlock;
    }

    private static int shapeIndex(LegConfiguration legs) {
        return (legs.northWest() ? 1 : 0) | (legs.northEast() ? 2 : 0)
                | (legs.southWest() ? 4 : 0) | (legs.southEast() ? 8 : 0);
    }

    private static VoxelShape[] buildShapes() {
        VoxelShape[] shapes = new VoxelShape[16];
        for (int bits = 0; bits < shapes.length; bits++) {
            LegConfiguration legs = new LegConfiguration(
                    (bits & 1) != 0, (bits & 2) != 0, (bits & 4) != 0, (bits & 8) != 0);
            shapes[shapeIndex(legs)] = BlockShapes.of(TableShape.boxes(legs), 0);
        }
        return shapes;
    }

    /** Los aldeanos y animales lo rodean: sin esto, un bloque que no es un cubo completo cuenta como paso libre. */
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
