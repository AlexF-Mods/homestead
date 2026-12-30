package io.github.alexf6.homestead.client;

import io.github.alexf6.homestead.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import io.github.alexf6.homestead.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;

public class HomesteadClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // El asiento es invisible: solo necesita un renderer vacío para no romper el cliente
        EntityRenderers.register(ModEntities.SEAT, NoopRenderer::new);
        MenuScreens.register(ModMenus.CARPENTRY, CarpentryScreen::new);
    }
}
