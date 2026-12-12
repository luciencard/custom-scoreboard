package com.faissal.customscoreboard.forge;

import com.faissal.customscoreboard.CustomScoreboard;
import com.faissal.customscoreboard.client.ScoreboardConfigScreen;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod(CustomScoreboard.MOD_ID)
public class CustomScoreboardForge {
    public CustomScoreboardForge(FMLJavaModLoadingContext context) {
        CustomScoreboard.init(FMLPaths.CONFIGDIR.get());
        // "Config" button in Forge's Mods list opens the same settings screen as Options > Scoreboard...
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new ScoreboardConfigScreen(parent)));
    }
}
