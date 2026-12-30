package io.github.alexf6.homestead;

import io.github.alexf6.homestead.entity.SeatEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {

    public static final EntityType<SeatEntity> SEAT = registerSeat();

    private ModEntities() {
    }

    /** Fuerza la carga de la clase, y con ella el registro, desde {@code onInitialize}. */
    public static void init() {
    }

    private static EntityType<SeatEntity> registerSeat() {
        ResourceKey<EntityType<?>> key = ResourceKey.create(
                Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Homestead.MOD_ID, "seat"));
        EntityType<SeatEntity> type = EntityType.Builder
                .<SeatEntity>of(SeatEntity::new, MobCategory.MISC)
                .sized(0.0F, 0.0F)
                // Sin noSave(): desde 26.3 nadie puede montar un tipo no serializable. SeatEntity evita el guardado.
                .noSummon()
                .clientTrackingRange(10)
                .build(key);
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, type);
    }
}
