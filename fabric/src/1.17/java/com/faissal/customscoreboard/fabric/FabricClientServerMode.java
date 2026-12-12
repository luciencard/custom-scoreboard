package com.faissal.customscoreboard.fabric;

import com.faissal.customscoreboard.server.ClientServerState;
import com.faissal.customscoreboard.server.ServerBoard;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** Client side of the server mode: receives the server board and sends edits. */
public final class FabricClientServerMode {
    private FabricClientServerMode() {}

    private static final ResourceLocation SYNC = new ResourceLocation("customscoreboard", "sync");
    private static final ResourceLocation EDIT = new ResourceLocation("customscoreboard", "edit");

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(SYNC, (client, handler, buf, responseSender) -> {
            String json = buf.readUtf(262144);
            client.execute(() -> ClientServerState.apply(ServerBoard.readSync(json)));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(ClientServerState::restore));
        ClientServerState.editSender = json -> {
            if (!ClientPlayNetworking.canSend(EDIT)) return;
            FriendlyByteBuf buf = PacketByteBufs.create();
            buf.writeUtf(json, 262144);
            ClientPlayNetworking.send(EDIT, buf);
        };
    }
}
