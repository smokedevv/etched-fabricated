package gg.moonflower.etched.core;

import net.fabricmc.api.ClientModInitializer;

public class EtchedClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Etched.LOGGER.info("Etched Client (Fabric 1.21.1) initialized.");
    }
}
