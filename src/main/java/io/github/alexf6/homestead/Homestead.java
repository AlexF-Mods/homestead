package io.github.alexf6.homestead;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Homestead implements ModInitializer {
    public static final String MOD_ID = "homestead";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        HomesteadConfig.load();
        ModEntities.init();
        ModBlocks.init();
        VillagerBeds.init();
        ModBlockEntities.init();
        ModMenus.init();
        LegacyIds.init();
        LOGGER.info("Homestead inicializado correctamente.");
    }
}
