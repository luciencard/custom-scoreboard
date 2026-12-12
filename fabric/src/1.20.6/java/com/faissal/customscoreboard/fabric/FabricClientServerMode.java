package com.faissal.customscoreboard.fabric;

import com.faissal.customscoreboard.server.ClientServerState;
import com.faissal.customscoreboard.server.EditPayload;
import com.faissal.customscoreboard.server.ServerBoard;
import com.faissal.customscoreboard.server.SyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Client side of the server mode: receives the server board and sends edits. */
public final class FabricClientServerMode {
    private FabricClientServerMode() {}

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(SyncPayload.TYPE,
                (payload, context) -> context.client().execute(() -> ClientServerState.apply(ServerBoard.readSync(payload.json()))));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(ClientServerState::restore));
        ClientServerState.editSender = json -> {
            if (ClientPlayNetworking.canSend(EditPayload.TYPE)) ClientPlayNetworking.send(new EditPayload(json));
        };
    }
}
