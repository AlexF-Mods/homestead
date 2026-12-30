package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.ModEntities;
import io.github.alexf6.homestead.core.SeatValidator;
import io.github.alexf6.homestead.entity.SeatEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Sienta a un jugador en un bloque. Lo comparten todos los asientos del mod.
 * <p>
 * El servidor decide todo: la distancia, el hueco libre encima y que el asiento no esté ocupado
 * se validan con {@link SeatValidator} antes de crear el {@link SeatEntity}.
 */
final class Seats {

    /**
     * Margen sobre el alcance del jugador, en bloques. El alcance llega hasta la cara que se pulsa y
     * {@link SeatValidator} mide hasta el centro del bloque, que está hasta ~0,87 bloques más lejos.
     */
    private static final double REACH_MARGIN = 1.0;

    private Seats() {
    }

    /**
     * @param yaw giro del asiento, en grados
     * @param seatHeight altura a la que se coloca el asiento sobre la base del bloque, en bloques;
     *                   pendiente de ajustar en juego
     */
    static InteractionResult trySit(Level level, BlockPos pos, Player player, float yaw, double seatHeight) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (player.isPassenger() || player.isSpectator() || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }

        boolean occupied = !serverLevel.getEntitiesOfClass(SeatEntity.class, new AABB(pos)).isEmpty();
        BlockPos above = pos.above();
        boolean aboveClear = serverLevel.getBlockState(above).getCollisionShape(serverLevel, above).isEmpty();
        boolean canSit = SeatValidator.canSit(
                pos.getX(), pos.getY(), pos.getZ(),
                player.getX(), player.getEyeY(), player.getZ(),
                player.blockInteractionRange() + REACH_MARGIN, occupied, aboveClear);
        if (!canSit) {
            return InteractionResult.PASS;
        }

        SeatEntity seat = ModEntities.SEAT.create(serverLevel, EntitySpawnReason.TRIGGERED);
        if (seat == null) {
            return InteractionResult.PASS;
        }
        seat.snapTo(pos.getX() + 0.5, pos.getY() + seatHeight, pos.getZ() + 0.5, yaw, 0.0F);
        seat.bindTo(pos);
        serverLevel.addFreshEntity(seat);
        if (!player.startRiding(seat)) {
            seat.discard();
            return InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }
}
