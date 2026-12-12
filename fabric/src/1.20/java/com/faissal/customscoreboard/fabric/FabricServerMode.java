package com.faissal.customscoreboard.fabric;

import com.faissal.customscoreboard.server.ServerMode;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** Server side of the server mode, using Fabric API networking and commands. */
public final class FabricServerMode {
    private FabricServerMode() {}

    static final ResourceLocation SYNC = new ResourceLocation("customscoreboard", "sync");
    static final ResourceLocation EDIT = new ResourceLocation("customscoreboard", "edit");

    public static void init() {
        ServerMode.init(FabricLoader.getInstance().getConfigDir(), (player, json) -> {
            if (!ServerPlayNetworking.canSend(player, SYNC)) return;
            FriendlyByteBuf buf = PacketByteBufs.create();
            buf.writeUtf(json, 262144);
            ServerPlayNetworking.send(player, SYNC, buf);
        });
        ServerPlayNetworking.registerGlobalReceiver(EDIT, (server, player, handler, buf, responseSender) -> {
            String json = buf.readUtf(262144);
            server.execute(() -> ServerMode.onEdit(player, json));
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> ServerMode.sync(handler.getPlayer()));
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> ServerMode.registerCommands(dispatcher));
    }
}
