package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.core.BlockBox;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Asiento de una plaza que mira hacia su frente: el taburete y el banco del parque. */
public class SeatBlock extends DecorBlock {

    private final double seatHeight;

    /** @param seatHeight altura del asiento sobre la base del bloque, en bloques */
    public SeatBlock(Properties properties, List<BlockBox> boxes, double seatHeight) {
        super(properties, boxes);
        this.seatHeight = seatHeight;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Seats.trySit(level, pos, player, state.getValue(FACING).toYRot(), seatHeight);
    }
}
