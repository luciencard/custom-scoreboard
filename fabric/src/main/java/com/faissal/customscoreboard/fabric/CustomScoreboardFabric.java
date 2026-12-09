package com.faissal.customscoreboard.fabric;

import com.faissal.customscoreboard.CustomScoreboard;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class CustomScoreboardFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CustomScoreboard.init(FabricLoader.getInstance().getConfigDir());
    }
}
