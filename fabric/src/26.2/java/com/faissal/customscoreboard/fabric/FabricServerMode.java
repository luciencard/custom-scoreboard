package com.faissal.customscoreboard.fabric;

import com.faissal.customscoreboard.server.EditPayload;
import com.faissal.customscoreboard.server.ServerMode;
import com.faissal.customscoreboard.server.SyncPayload;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

/** Server side of the server mode, using Fabric API networking and commands. */
public final class FabricServerMode {
    private FabricServerMode() {}

    public static void init() {
        PayloadTypeRegistry.clientboundPlay().register(SyncPayload.TYPE, SyncPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(EditPayload.TYPE, EditPayload.CODEC);
        ServerMode.init(FabricLoader.getInstance().getConfigDir(), (player, json) -> {
            if (ServerPlayNetworking.canSend(player, SyncPayload.TYPE)) ServerPlayNetworking.send(player, new SyncPayload(json));
        });
        ServerPlayNetworking.registerGlobalReceiver(EditPayload.TYPE, (payload, context) -> ServerMode.onEdit(context.player(), payload.json()));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> ServerMode.sync(handler.getPlayer()));
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> ServerMode.registerCommands(dispatcher));
    }
}
