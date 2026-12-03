package gg.moonflower.etched.core;

import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public class Etched implements ModInitializer {

    public static final String MOD_ID = "etched";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        LOGGER.info("Etched (Fabric 1.21.1) initialized.");
    }

    public static ResourceLocation etchedPath(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
