package com.faissal.customscoreboard.neoforge;

import com.faissal.customscoreboard.CustomScoreboard;
import com.faissal.customscoreboard.client.ScoreboardConfigScreen;
import com.faissal.customscoreboard.server.ClientServerState;
import com.faissal.customscoreboard.server.EditPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = CustomScoreboard.MOD_ID, dist = Dist.CLIENT)
public class CustomScoreboardNeoForge {
    public CustomScoreboardNeoForge(ModContainer container) {
        CustomScoreboard.init(FMLPaths.CONFIGDIR.get());
        // Also expose the screen in NeoForge's "Mods" list -> Config button
        container.registerExtensionPoint(IConfigScreenFactory.class, (mc, parent) -> new ScoreboardConfigScreen(parent));
        // Server mode, client side: send edits to the server, go back to our own board when leaving
        // (vanilla packet: the NeoForge helper class moved during 1.21.6 - 1.21.10)
        ClientServerState.editSender = json -> {
            var conn = net.minecraft.client.Minecraft.getInstance().getConnection();
            if (conn != null && conn.hasChannel(EditPayload.TYPE))
                conn.send(new net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket(new EditPayload(json)));
        };
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, e -> ClientServerState.restore());
    }
}
