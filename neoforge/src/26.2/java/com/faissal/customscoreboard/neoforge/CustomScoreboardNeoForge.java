package com.faissal.customscoreboard.neoforge;

import com.faissal.customscoreboard.CustomScoreboard;
import com.faissal.customscoreboard.client.ScoreboardConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = CustomScoreboard.MOD_ID, dist = Dist.CLIENT)
public class CustomScoreboardNeoForge {
    public CustomScoreboardNeoForge(ModContainer container) {
        CustomScoreboard.init(FMLPaths.CONFIGDIR.get());
        // Also expose the screen in NeoForge's "Mods" list -> Config button
        container.registerExtensionPoint(IConfigScreenFactory.class, (mc, parent) -> new ScoreboardConfigScreen(parent));
    }
}
