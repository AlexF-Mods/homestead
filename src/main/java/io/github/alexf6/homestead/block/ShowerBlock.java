package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.core.BlockBox;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Ducha de pared. Abierta, moja lo que hay debajo y apaga a quien esté ardiendo. */
public class ShowerBlock extends TapBlock {

    private static final int CHECK_TICKS = 10;
    /** Bloques de caída del agua: una ducha puesta a la altura de la cabeza llega al suelo. */
    private static final double DROP = 2.5;
    private static final int DROPS_PER_TICK = 5;

    public ShowerBlock(Properties properties, List<BlockBox> boxes, Vec3 spout) {
        super(properties, boxes, spout);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        InteractionResult result = super.useWithoutItem(state, level, pos, player, hit);
        if (!level.isClientSide() && level.getBlockState(pos).getValue(RUNNING)) {
            level.scheduleTick(pos, this, CHECK_TICKS);
        }
        return result;
    }

    /** Solo trabaja mientras está abierta. O(entidades bajo la ducha). */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(RUNNING)) {
            return;
        }
        Vec3 at = spoutAt(state, pos);
        AABB water = new AABB(at.x - 0.4, at.y - DROP, at.z - 0.4, at.x + 0.4, at.y, at.z + 0.4);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, water, LivingEntity::isOnFire)) {
            entity.clearFire();
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4F, 1.6F);
        }
        level.scheduleTick(pos, this, CHECK_TICKS);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(RUNNING)) {
            return;
        }
        Vec3 at = spoutAt(state, pos);
        for (int i = 0; i < DROPS_PER_TICK; i++) {
            level.addParticle(ParticleTypes.FALLING_WATER, at.x + spread(random), at.y, at.z + spread(random), 0.0, 0.0, 0.0);
        }
        if (random.nextInt(8) == 0) {
            level.playLocalSound(pos, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, 0.4F, 1.6F, false);
        }
    }

    private static double spread(RandomSource random) {
        return (random.nextDouble() - 0.5) * 0.35;
    }
}
