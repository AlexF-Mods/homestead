package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.core.BlockBox;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Chimenea que se enciende y se apaga. Es decorativa: da luz, pero no quema ni cocina. */
public class FireplaceBlock extends SwitchableBlock {

    public FireplaceBlock(Properties properties, List<BlockBox> boxes) {
        super(properties, boxes);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        Direction facing = state.getValue(FACING);
        double side = (random.nextDouble() - 0.5) * 0.4;
        double x = pos.getX() + 0.5 + facing.getStepX() * 0.15 + facing.getStepZ() * side;
        double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.15 + facing.getStepX() * side;
        level.addParticle(ParticleTypes.SMALL_FLAME, x, pos.getY() + 0.35, z, 0.0, 0.01, 0.0);
        if (random.nextInt(10) == 0) {
            level.playLocalSound(pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.5F, 0.9F + random.nextFloat() * 0.3F, false);
        }
    }
}
