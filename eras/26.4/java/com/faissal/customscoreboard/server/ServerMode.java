package com.faissal.customscoreboard.server;

import com.mojang.brigadier.CommandDispatcher;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.function.BiConsumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

/**
 * Server mode for this Minecraft version: connects {@link ServerModeCore} (commands, permissions, syncing)
 * to this version's classes. The loader gives a function that sends the sync JSON to one player.
 */
public final class ServerMode {
    private ServerMode() {}

    private static BiConsumer<ServerPlayer, String> sender = (p, json) -> {};
    private static MinecraftServer server;
    private static final Impl IMPL = new Impl();

    public static void init(Path configDir, BiConsumer<ServerPlayer, String> sendToPlayer) {
        ServerBoard.load(configDir);
        sender = sendToPlayer;
    }

    /** A player joined: send them the server scoreboard. */
    public static void sync(ServerPlayer p) {
        server = p.level().getServer();
        IMPL.sync(p);
    }

    /** A player saved the settings screen while connected. */
    public static void onEdit(ServerPlayer p, String json) {
        server = p.level().getServer();
        IMPL.onEdit(p, json);
    }

    public static void registerCommands(CommandDispatcher<CommandSourceStack> d) {
        IMPL.register(d);
    }

    private static final class Impl extends ServerModeCore<CommandSourceStack, ServerPlayer> {
        @Override protected boolean isOperator(CommandSourceStack s) { return s.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER); }
        @Override protected ServerPlayer playerOf(CommandSourceStack s) {
            return s.getEntity() instanceof ServerPlayer ? (ServerPlayer) s.getEntity() : null;
        }
        @Override protected boolean isOperatorPlayer(ServerPlayer p) { return p.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER); }
        @Override protected String nameOf(ServerPlayer p) { return p.getName().getString(); }
        @Override protected void reply(CommandSourceStack s, String m, boolean success) {
            if (success) s.sendSuccess(() -> Component.literal(m), false);
            else s.sendFailure(Component.literal(m));
        }
        @Override protected Collection<ServerPlayer> onlinePlayers(CommandSourceStack s) {
            if (s != null) server = s.getServer();
            return server == null ? Collections.<ServerPlayer>emptyList() : server.getPlayerList().getPlayers();
        }
        @Override protected void send(ServerPlayer p, String json) { sender.accept(p, json); }
    }
}
