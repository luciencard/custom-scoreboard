package com.faissal.customscoreboard.fabric;

import com.faissal.customscoreboard.CustomScoreboard;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class CustomScoreboardFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CustomScoreboard.init(FabricLoader.getInstance().getConfigDir());
        if (FabricLoader.getInstance().isModLoaded("fabric-networking-api-v1")) {
            callIfPresent("com.faissal.customscoreboard.fabric.FabricClientServerMode");
        }
    }

    /** Calls the static init() of a class that only exists for Minecraft versions with the server mode. */
    static void callIfPresent(String className) {
        try {
            Class.forName(className).getMethod("init").invoke(null);
        } catch (ClassNotFoundException ignored) {
            // this Minecraft version has no server mode
        } catch (ReflectiveOperationException e) {
            CustomScoreboard.LOGGER.warn("Could not start the server mode", e);
        }
    }
}
