package io.github.alexf6.homestead.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Invisible, non-persistent entity used solely to mount players onto chairs and sofas.
 * <p>
 * Discards itself automatically when the passenger dismounts, disconnects, or if the
 * seat block is broken.
 */
public class SeatEntity extends Entity {

    /** Block that supports this seat; the seat is discarded once it is air. Server side only. */
    private BlockPos seatBlock;

    public SeatEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    /**
     * Binds the seat to its supporting block, independently of the height the entity spawns at.
     */
    public void bindTo(BlockPos seatBlock) {
        this.seatBlock = seatBlock.immutable();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        // No synchronized data needed for seat
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        // Ephemeral: not loaded from disk
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        // Ephemeral: not saved to disk
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    /** El asiento no se escribe en el mundo: se crea al sentarse y se descarta al levantarse. */
    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            // Un tick de gracia para que el jugador se monte tras el spawn; después,
            // el asiento se descarta si queda vacío o si el bloque que lo sostiene desaparece
            if (tickCount > 1 && (!isVehicle() || isSupportMissing())) {
                discard();
            }
        }
    }

    private boolean isSupportMissing() {
        return seatBlock != null && level().getBlockState(seatBlock).isAir();
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!level().isClientSide()) {
            discard();
        }
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        return Vec3.ZERO;
    }

    /** Baja al pasajero al primer hueco libre: encima del asiento, delante o a los lados. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        BlockPos pos = blockPosition();
        BlockPos[] candidates = new BlockPos[] {
                pos.above(),
                pos.relative(getDirection()),
                pos.north(),
                pos.south(),
                pos.east(),
                pos.west()
        };
        for (BlockPos candidate : candidates) {
            double floor = level().getBlockFloorHeight(candidate);
            if (!DismountHelper.isBlockFloorValid(floor)) {
                continue;
            }
            Vec3 target = new Vec3(candidate.getX() + 0.5, candidate.getY() + floor, candidate.getZ() + 0.5);
            for (Pose pose : passenger.getDismountPoses()) {
                if (DismountHelper.canDismountTo(level(), target, passenger, pose)) {
                    passenger.setPose(pose);
                    return target;
                }
            }
        }
        return new Vec3(getX(), pos.getY() + 1.0, getZ());
    }
}
