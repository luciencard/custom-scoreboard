package com.faissal.customscoreboard.forge;

import com.faissal.customscoreboard.CustomScoreboard;
import com.faissal.customscoreboard.server.ClientServerState;
import com.faissal.customscoreboard.server.EditPayload;
import com.faissal.customscoreboard.server.ServerBoard;
import com.faissal.customscoreboard.server.ServerMode;
import com.faissal.customscoreboard.server.SyncPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.SimpleChannel;

@Mod(CustomScoreboard.MOD_ID)
public class CustomScoreboardForge {
    /** Optional channel: players and servers without the mod still connect. */
    static final SimpleChannel CHANNEL = ChannelBuilder
            .named(Identifier.fromNamespaceAndPath(CustomScoreboard.MOD_ID, "main"))
            .networkProtocolVersion(1).optional().simpleChannel()
            .messageBuilder(SyncPayload.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(SyncPayload.CODEC)
                .consumerMainThread((msg, ctx) -> ClientServerState.apply(ServerBoard.readSync(msg.json())))
                .add()
            .messageBuilder(EditPayload.class, NetworkDirection.PLAY_TO_SERVER)
                .codec(EditPayload.CODEC)
                .consumerMainThread((msg, ctx) -> { if (ctx.getSender() != null) ServerMode.onEdit(ctx.getSender(), msg); })
                .add()
            .build();

    public CustomScoreboardForge(FMLJavaModLoadingContext context) {
        // Server mode (works on dedicated servers and on the integrated server)
        ServerMode.init(FMLPaths.CONFIGDIR.get(), (player, payload) -> {
            if (CHANNEL.isRemotePresent(player.connection.getConnection())) CHANNEL.send(payload, player.connection.getConnection());
        });
        RegisterCommandsEvent.BUS.addListener(e -> ServerMode.registerCommands(e.getDispatcher()));
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(e -> {
            if (e.getEntity() instanceof ServerPlayer sp) ServerMode.sync(sp);
        });
        if (FMLEnvironment.dist == Dist.CLIENT) ForgeClient.init(context);
    }
}
