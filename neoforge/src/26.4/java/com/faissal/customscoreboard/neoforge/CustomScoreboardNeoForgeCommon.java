package com.faissal.customscoreboard.neoforge;

import com.faissal.customscoreboard.CustomScoreboard;
import com.faissal.customscoreboard.server.ClientServerState;
import com.faissal.customscoreboard.server.EditPayload;
import com.faissal.customscoreboard.server.ServerBoard;
import com.faissal.customscoreboard.server.ServerMode;
import com.faissal.customscoreboard.server.SyncPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Runs on servers and clients: the server mode (command, sync with players). */
@Mod(CustomScoreboard.MOD_ID)
public class CustomScoreboardNeoForgeCommon {
    public CustomScoreboardNeoForgeCommon(IEventBus modBus) {
        ServerMode.init(FMLPaths.CONFIGDIR.get(), (player, json) -> {
            if (player.connection.hasChannel(SyncPayload.TYPE)) PacketDistributor.sendToPlayer(player, new SyncPayload(json));
        });
        modBus.addListener(RegisterPayloadHandlersEvent.class, e -> e.registrar("1").optional()
                .playToClient(SyncPayload.TYPE, SyncPayload.CODEC,
                        (payload, ctx) -> ctx.enqueueWork(() -> ClientServerState.apply(ServerBoard.readSync(payload.json()))))
                .playToServer(EditPayload.TYPE, EditPayload.CODEC,
                        (payload, ctx) -> ctx.enqueueWork(() -> ServerMode.onEdit((ServerPlayer) ctx.player(), payload.json()))));
        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, e -> ServerMode.registerCommands(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, e -> {
            if (e.getEntity() instanceof ServerPlayer sp) ServerMode.sync(sp);
        });
    }
}
