package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.core.BlockBox;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Grifo que se abre y se cierra. Con un cubo o un frasco vacío en la mano, los llena de agua. */
public class TapBlock extends DecorBlock {

    public static final BooleanProperty RUNNING = BooleanProperty.create("running");

    private final Vec3 spout;

    /** @param spout salida del agua en dieciseisavos, con el frente al norte */
    public TapBlock(Properties properties, List<BlockBox> boxes, Vec3 spout) {
        super(properties, boxes);
        this.spout = spout.scale(1.0 / 16.0);
        registerDefaultState(defaultBlockState().setValue(RUNNING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(RUNNING);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            boolean running = !state.getValue(RUNNING);
            level.setBlock(pos, state.setValue(RUNNING, running), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, running ? 1.2F : 1.0F);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (held.is(Items.BUCKET)) {
            return fill(held, new ItemStack(Items.WATER_BUCKET), SoundEvents.BUCKET_FILL, level, pos, player, hand);
        }
        if (held.is(Items.GLASS_BOTTLE)) {
            return fill(held, PotionContents.createItemStack(Items.POTION, Potions.WATER), SoundEvents.BOTTLE_FILL,
                    level, pos, player, hand);
        }
        return super.useItemOn(held, state, level, pos, player, hand, hit);
    }

    private static InteractionResult fill(ItemStack empty, ItemStack full, SoundEvent sound, Level level, BlockPos pos,
                                          Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(empty, player, full));
            level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(RUNNING)) {
            Vec3 at = spoutAt(state, pos);
            level.addParticle(ParticleTypes.FALLING_WATER, at.x, at.y, at.z, 0.0, 0.0, 0.0);
            if (random.nextInt(12) == 0) {
                level.playLocalSound(pos, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, 0.3F, 1.4F, false);
            }
        }
    }

    /** La salida del agua en el mundo, girada con el bloque. */
    protected final Vec3 spoutAt(BlockState state, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        double x = spout.x;
        double z = spout.z;
        for (int turn = BlockShapes.turnsFor(facing); turn > 0; turn--) {
            double oldX = x;
            x = 1.0 - z;
            z = oldX;
        }
        return new Vec3(pos.getX() + x, pos.getY() + spout.y, pos.getZ() + z);
    }
}
