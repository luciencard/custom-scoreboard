package com.faissal.customscoreboard.forge;

import com.faissal.customscoreboard.CustomScoreboard;
import com.faissal.customscoreboard.client.ScoreboardConfigScreen;
import com.faissal.customscoreboard.server.ClientServerState;
import com.faissal.customscoreboard.server.EditPayload;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

/** Client-only setup, kept apart so dedicated servers never load client classes. */
final class ForgeClient {
    static void init(FMLJavaModLoadingContext context) {
        CustomScoreboard.init(FMLPaths.CONFIGDIR.get());
        // "Config" button in Forge's Mods list opens the same settings screen as Options > Scoreboard...
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new ScoreboardConfigScreen(parent)));
        ClientServerState.editSender = json -> {
            var conn = Minecraft.getInstance().getConnection();
            if (conn != null && CustomScoreboardForge.CHANNEL.isRemotePresent(conn.getConnection()))
                CustomScoreboardForge.CHANNEL.send(new EditPayload(json), conn.getConnection());
        };
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> ClientServerState.restore());
    }
}
