package com.faissal.customscoreboard.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** Runs on servers and clients. Turns on the server mode when Fabric API is installed (and this version has it). */
public class CustomScoreboardFabricMain implements ModInitializer {
    @Override
    public void onInitialize() {
        if (FabricLoader.getInstance().isModLoaded("fabric-networking-api-v1")
                && (FabricLoader.getInstance().isModLoaded("fabric-command-api-v2")
                    || FabricLoader.getInstance().isModLoaded("fabric-command-api-v1"))) {
            CustomScoreboardFabric.callIfPresent("com.faissal.customscoreboard.fabric.FabricServerMode");
        }
    }
}
