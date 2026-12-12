package com.faissal.customscoreboard.server;

import com.faissal.customscoreboard.config.ScoreboardConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

import java.util.function.BiConsumer;

/**
 * Server mode logic shared by every loader: the /customscoreboard (or /csb) command and syncing.
 * The loader gives a function that sends a {@link SyncPayload} to one player.
 */
public final class ServerMode {
    private ServerMode() {}

    private static BiConsumer<ServerPlayer, SyncPayload> sender = (p, s) -> {};

    public static void init(java.nio.file.Path configDir, BiConsumer<ServerPlayer, SyncPayload> sendToPlayer) {
        ServerBoard.load(configDir);
        sender = sendToPlayer;
    }

    // ---- permissions ----

    public static boolean isOperator(ServerPlayer p) {
        return p.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }

    public static boolean canEdit(ServerPlayer p) {
        return ServerBoard.get().canEdit(p.getPlainTextName(), isOperator(p));
    }

    private static boolean isOperator(CommandSourceStack s) {
        return s.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }

    private static boolean canEdit(CommandSourceStack s) {
        if (isOperator(s)) return true;
        ServerPlayer p = s.getPlayer();
        return p != null && ServerBoard.get().isEditor(p.getPlainTextName());
    }

    // ---- syncing ----

    public static void sync(ServerPlayer p) {
        sender.accept(p, new SyncPayload(ServerBoard.get().syncJson(canEdit(p))));
    }

    public static void syncAll(MinecraftServer server) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) sync(p);
    }

    /** A player saved the settings screen while connected: apply it if they may edit. */
    public static void onEdit(ServerPlayer p, EditPayload edit) {
        if (!canEdit(p)) {
            sync(p); // undo their local change
            return;
        }
        ServerBoard.get().board = ScoreboardConfig.fromJson(edit.json());
        ServerBoard.save();
        syncAll(p.level().getServer());
    }

    // ---- command ----

    public static void registerCommands(CommandDispatcher<CommandSourceStack> d) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("customscoreboard")
                .requires(ServerMode::canEdit)
                .executes(ServerMode::status)
                .then(Commands.literal("server").requires(ServerMode::isOperator)
                        .then(Commands.literal("on").executes(c -> setEnforced(c, true)))
                        .then(Commands.literal("off").executes(c -> setEnforced(c, false))))
                .then(Commands.literal("playershide").requires(ServerMode::isOperator)
                        .then(Commands.literal("on").executes(c -> setPlayersCanHide(c, true)))
                        .then(Commands.literal("off").executes(c -> setPlayersCanHide(c, false))))
                .then(Commands.literal("allow").requires(ServerMode::isOperator)
                        .then(Commands.argument("player", StringArgumentType.word())
                                .suggests((c, b) -> {
                                    for (ServerPlayer p : c.getSource().getServer().getPlayerList().getPlayers()) b.suggest(p.getPlainTextName());
                                    return b.buildFuture();
                                })
                                .executes(c -> allow(c, true))))
                .then(Commands.literal("disallow").requires(ServerMode::isOperator)
                        .then(Commands.argument("player", StringArgumentType.word())
                                .suggests((c, b) -> {
                                    for (String n : ServerBoard.get().editors) b.suggest(n);
                                    return b.buildFuture();
                                })
                                .executes(c -> allow(c, false))))
                .then(Commands.literal("editors").executes(ServerMode::listEditors))
                .then(Commands.literal("set")
                        .then(Commands.argument("option", StringArgumentType.word())
                                .suggests((c, b) -> {
                                    for (String n : ScoreboardConfig.optionNames()) if (n.toLowerCase().startsWith(b.getRemainingLowerCase())) b.suggest(n);
                                    return b.buildFuture();
                                })
                                .then(Commands.argument("value", StringArgumentType.greedyString()).executes(ServerMode::set))))
                .then(Commands.literal("get")
                        .then(Commands.argument("option", StringArgumentType.word())
                                .suggests((c, b) -> {
                                    for (String n : ScoreboardConfig.optionNames()) if (n.toLowerCase().startsWith(b.getRemainingLowerCase())) b.suggest(n);
                                    return b.buildFuture();
                                })
                                .executes(ServerMode::get)))
                .then(Commands.literal("reset").executes(ServerMode::reset))
                .then(Commands.literal("reload").requires(ServerMode::isOperator).executes(ServerMode::reload));
        LiteralCommandNode<CommandSourceStack> node = d.register(root);
        d.register(Commands.literal("csb").requires(ServerMode::canEdit).executes(ServerMode::status).redirect(node));
    }

    private static void ok(CommandContext<CommandSourceStack> c, String msg) {
        c.getSource().sendSuccess(() -> Component.literal("[Custom Scoreboard] " + msg), true);
    }

    private static int status(CommandContext<CommandSourceStack> c) {
        ServerBoard b = ServerBoard.get();
        ok(c, "Server mode: " + (b.enforced ? "ON" : "OFF") + ", players can hide it: " + (b.playersCanHide ? "yes" : "no")
                + ", editors: " + (b.editors.isEmpty() ? "(operators only)" : String.join(", ", b.editors))
                + ". Use /csb set <option> <value> or open Options > Scoreboard...");
        return 1;
    }

    private static int setEnforced(CommandContext<CommandSourceStack> c, boolean on) {
        ServerBoard.get().enforced = on;
        ServerBoard.save();
        syncAll(c.getSource().getServer());
        ok(c, on ? "Server mode ON: every player now sees the server scoreboard." : "Server mode OFF: players use their own scoreboard again.");
        return 1;
    }

    private static int setPlayersCanHide(CommandContext<CommandSourceStack> c, boolean on) {
        ServerBoard.get().playersCanHide = on;
        ServerBoard.save();
        syncAll(c.getSource().getServer());
        ok(c, on ? "Players can hide the server scoreboard for themselves." : "Players can no longer hide the server scoreboard.");
        return 1;
    }

    private static int allow(CommandContext<CommandSourceStack> c, boolean allow) {
        String name = StringArgumentType.getString(c, "player");
        boolean changed = allow ? ServerBoard.get().addEditor(name) : ServerBoard.get().removeEditor(name);
        syncAll(c.getSource().getServer());
        if (allow) ok(c, changed ? name + " can now edit the server scoreboard." : name + " could already edit it.");
        else ok(c, changed ? name + " can no longer edit the server scoreboard." : name + " was not an editor.");
        return 1;
    }

    private static int listEditors(CommandContext<CommandSourceStack> c) {
        java.util.List<String> e = ServerBoard.get().editors;
        ok(c, e.isEmpty() ? "Only operators can edit the server scoreboard." : "Editors (besides operators): " + String.join(", ", e));
        return 1;
    }

    private static int set(CommandContext<CommandSourceStack> c) {
        String option = StringArgumentType.getString(c, "option");
        String value = StringArgumentType.getString(c, "value");
        String err = ServerBoard.get().board.setOption(option, value);
        if (err != null) {
            c.getSource().sendFailure(Component.literal("[Custom Scoreboard] " + err));
            return 0;
        }
        ServerBoard.save();
        syncAll(c.getSource().getServer());
        ok(c, option + " = " + ServerBoard.get().board.getOption(option));
        return 1;
    }

    private static int get(CommandContext<CommandSourceStack> c) {
        String option = StringArgumentType.getString(c, "option");
        String v = ServerBoard.get().board.getOption(option);
        if (v == null) {
            c.getSource().sendFailure(Component.literal("[Custom Scoreboard] Unknown option: " + option));
            return 0;
        }
        ok(c, option + " = " + v);
        return 1;
    }

    private static int reset(CommandContext<CommandSourceStack> c) {
        ServerBoard.get().board = new ScoreboardConfig();
        ServerBoard.save();
        syncAll(c.getSource().getServer());
        ok(c, "Server scoreboard reset to defaults.");
        return 1;
    }

    private static int reload(CommandContext<CommandSourceStack> c) {
        ServerBoard.reloadFromDisk();
        syncAll(c.getSource().getServer());
        ok(c, "Reloaded customscoreboard-server.json.");
        return 1;
    }
}
