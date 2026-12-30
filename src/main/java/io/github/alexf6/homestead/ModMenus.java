package io.github.alexf6.homestead;

import io.github.alexf6.homestead.menu.CarpentryMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.resources.Identifier;

/** Tipos de menú del mod. */
public final class ModMenus {

    public static final MenuType<CarpentryMenu> CARPENTRY = Registry.register(
            BuiltInRegistries.MENU,
            Identifier.fromNamespaceAndPath(Homestead.MOD_ID, "carpentry"),
            new MenuType<>(CarpentryMenu::new, FeatureFlags.VANILLA_SET));

    private ModMenus() {
    }

    /** Fuerza la carga de la clase, y con ella el registro, desde {@code onInitialize}. */
    public static void init() {
    }
}
