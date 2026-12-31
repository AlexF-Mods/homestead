package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.core.RoomBoxes;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Bañera de dos bloques. Vacía, un clic la llena; llena, el clic mete a quien la usa; agachado, se vacía. Como la cama,
 * mira de los pies a la cabecera, y el objeto lo suelta la cabecera.
 */
public class BathtubBlock extends HorizontalDirectionalBlock {

    public static final EnumProperty<BedPart> PART = BlockStateProperties.BED_PART;
    public static final BooleanProperty FILLED = BooleanProperty.create("filled");

    /** Altura a la que se sienta quien se baña, en bloques. */
    private static final double SEAT_HEIGHT = 0.12;

    private static final Map<Direction, VoxelShape> HEAD = BlockShapes.facings(RoomBoxes.BATHTUB_HEAD);
    private static final Map<Direction, VoxelShape> FOOT = BlockShapes.facings(RoomBoxes.BATHTUB_FOOT);

    public BathtubBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, BedPart.FOOT)
                .setValue(FILLED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, FILLED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (state.getValue(PART) == BedPart.HEAD ? HEAD : FOOT).get(state.getValue(FACING));
    }

    /** Hacia la otra mitad. */
    private static Direction toOther(BlockState state) {
        Direction facing = state.getValue(FACING);
        return state.getValue(PART) == BedPart.FOOT ? facing : facing.getOpposite();
    }

    private boolean isOther(BlockState state, BlockState other) {
        return other.is(this) && other.getValue(PART) != state.getValue(PART) && other.getValue(FACING) == state.getValue(FACING);
    }

    /** No se coloca si delante no cabe la otra mitad. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection();
        BlockPos head = context.getClickedPos().relative(facing);
        Level level = context.getLevel();
        return level.getBlockState(head).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(head)
                ? defaultBlockState().setValue(FACING, facing) : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.relative(state.getValue(FACING)), state.setValue(PART, BedPart.HEAD), Block.UPDATE_ALL);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (direction == toOther(state)) {
            // Las dos mitades comparten el agua
            return isOther(state, neighborState) ? state.setValue(FILLED, neighborState.getValue(FILLED))
                    : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    /** En creativo, romper los pies no debe soltar la bañera. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && player.preventsBlockDrops() && state.getValue(PART) == BedPart.FOOT) {
            BlockPos head = pos.relative(toOther(state));
            if (isOther(state, level.getBlockState(head))) {
                level.setBlock(head, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        boolean filled = state.getValue(FILLED);
        if (filled && !player.isShiftKeyDown()) {
            BlockPos head = state.getValue(PART) == BedPart.HEAD ? pos : pos.relative(toOther(state));
            InteractionResult result = Seats.trySit(level, head, player, state.getValue(FACING).getOpposite().toYRot(), SEAT_HEIGHT);
            if (!level.isClientSide() && player.isPassenger()) {
                player.clearFire();
                level.playSound(null, head, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.3F, 1.2F);
            }
            return result;
        }
        if (filled == player.isShiftKeyDown() && !level.isClientSide()) {
            level.setBlock(pos, state.setValue(FILLED, !filled), Block.UPDATE_ALL);
            level.playSound(null, pos, filled ? SoundEvents.BUCKET_FILL : SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 0.8F);
        }
        return InteractionResult.SUCCESS;
    }

    /** Los aldeanos y animales la rodean: sin esto, un bloque que no es un cubo completo cuenta como paso libre. */
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
