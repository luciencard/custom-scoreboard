package com.faissal.customscoreboard.server;

import com.faissal.customscoreboard.config.ScoreboardConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;

import java.util.Collection;
import java.util.List;

/**
 * Server mode logic, the same for every Minecraft version: the /customscoreboard (or /csb) command,
 * who may edit, and syncing the server scoreboard to players. Only Brigadier and pure Java here.
 * Each Minecraft version gives a small subclass that knows its own command source (S) and player (P) classes.
 */
public abstract class ServerModeCore<S, P> {

    // ---- what each Minecraft version provides ----

    protected abstract boolean isOperator(S source);
    /** The player who ran the command, or null (console, command block). */
    protected abstract P playerOf(S source);
    protected abstract boolean isOperatorPlayer(P player);
    protected abstract String nameOf(P player);
    protected abstract void reply(S source, String message, boolean success);
    /** Every player on the server right now. */
    protected abstract Collection<P> onlinePlayers(S sourceOrNull);
    /** Sends the sync JSON to one player (does nothing if the player does not have the mod). */
    protected abstract void send(P player, String json);

    // ---- permissions ----

    public boolean canEdit(P p) {
        return ServerBoard.get().canEdit(nameOf(p), isOperatorPlayer(p));
    }

    private boolean canEditSource(S s) {
        if (isOperator(s)) return true;
        P p = playerOf(s);
        return p != null && ServerBoard.get().isEditor(nameOf(p));
    }

    // ---- syncing ----

    public void sync(P p) {
        send(p, ServerBoard.get().syncJson(canEdit(p)));
    }

    public void syncAll(S sourceOrNull) {
        for (P p : onlinePlayers(sourceOrNull)) sync(p);
    }

    /** A player saved the settings screen while connected: apply it if they may edit. */
    public void onEdit(P p, String json) {
        if (!canEdit(p)) {
            sync(p); // undo their local change
            return;
        }
        ServerBoard.get().board = ScoreboardConfig.fromJson(json);
        ServerBoard.save();
        syncAll(null);
    }

    // ---- command ----

    private static <T> LiteralArgumentBuilder<T> lit(String name) { return LiteralArgumentBuilder.literal(name); }
    private static <T> RequiredArgumentBuilder<T, String> word(String name) { return RequiredArgumentBuilder.argument(name, StringArgumentType.word()); }

    public void register(CommandDispatcher<S> d) {
        LiteralArgumentBuilder<S> root = ServerModeCore.<S>lit("customscoreboard")
                .requires(this::canEditSource)
                .executes(this::status)
                .then(ServerModeCore.<S>lit("server").requires(this::isOperator)
                        .then(ServerModeCore.<S>lit("on").executes(c -> setEnforced(c, true)))
                        .then(ServerModeCore.<S>lit("off").executes(c -> setEnforced(c, false))))
                .then(ServerModeCore.<S>lit("playershide").requires(this::isOperator)
                        .then(ServerModeCore.<S>lit("on").executes(c -> setPlayersCanHide(c, true)))
                        .then(ServerModeCore.<S>lit("off").executes(c -> setPlayersCanHide(c, false))))
                .then(ServerModeCore.<S>lit("allow").requires(this::isOperator)
                        .then(ServerModeCore.<S>word("player")
                                .suggests((c, b) -> {
                                    for (P p : onlinePlayers(c.getSource())) b.suggest(nameOf(p));
                                    return b.buildFuture();
                                })
                                .executes(c -> allow(c, true))))
                .then(ServerModeCore.<S>lit("disallow").requires(this::isOperator)
                        .then(ServerModeCore.<S>word("player")
                                .suggests((c, b) -> {
                                    for (String n : ServerBoard.get().editors) b.suggest(n);
                                    return b.buildFuture();
                                })
                                .executes(c -> allow(c, false))))
                .then(ServerModeCore.<S>lit("editors").executes(this::listEditors))
                .then(ServerModeCore.<S>lit("set")
                        .then(ServerModeCore.<S>word("option")
                                .suggests((c, b) -> {
                                    String typed = b.getRemaining().toLowerCase();
                                    for (String n : ScoreboardConfig.optionNames()) if (n.toLowerCase().startsWith(typed)) b.suggest(n);
                                    return b.buildFuture();
                                })
                                .then(RequiredArgumentBuilder.<S, String>argument("value", StringArgumentType.greedyString()).executes(this::set))))
                .then(ServerModeCore.<S>lit("get")
                        .then(ServerModeCore.<S>word("option")
                                .suggests((c, b) -> {
                                    String typed = b.getRemaining().toLowerCase();
                                    for (String n : ScoreboardConfig.optionNames()) if (n.toLowerCase().startsWith(typed)) b.suggest(n);
                                    return b.buildFuture();
                                })
                                .executes(this::get)))
                .then(ServerModeCore.<S>lit("reset").executes(this::reset))
                .then(ServerModeCore.<S>lit("reload").requires(this::isOperator).executes(this::reload));
        LiteralCommandNode<S> node = d.register(root);
        d.register(ServerModeCore.<S>lit("csb").requires(this::canEditSource).executes(this::status).redirect(node));
    }

    private void ok(CommandContext<S> c, String msg) { reply(c.getSource(), "[Custom Scoreboard] " + msg, true); }
    private int fail(CommandContext<S> c, String msg) { reply(c.getSource(), "[Custom Scoreboard] " + msg, false); return 0; }

    private int status(CommandContext<S> c) {
        ServerBoard b = ServerBoard.get();
        ok(c, "Server mode: " + (b.enforced ? "ON" : "OFF") + ", players can hide it: " + (b.playersCanHide ? "yes" : "no")
                + ", editors: " + (b.editors.isEmpty() ? "(operators only)" : String.join(", ", b.editors))
                + ". Use /csb set <option> <value> or open Options > Scoreboard...");
        return 1;
    }

    private int setEnforced(CommandContext<S> c, boolean on) {
        ServerBoard.get().enforced = on;
        ServerBoard.save();
        syncAll(c.getSource());
        ok(c, on ? "Server mode ON: every player now sees the server scoreboard." : "Server mode OFF: players use their own scoreboard again.");
        return 1;
    }

    private int setPlayersCanHide(CommandContext<S> c, boolean on) {
        ServerBoard.get().playersCanHide = on;
        ServerBoard.save();
        syncAll(c.getSource());
        ok(c, on ? "Players can hide the server scoreboard for themselves." : "Players can no longer hide the server scoreboard.");
        return 1;
    }

    private int allow(CommandContext<S> c, boolean allow) {
        String name = StringArgumentType.getString(c, "player");
        boolean changed = allow ? ServerBoard.get().addEditor(name) : ServerBoard.get().removeEditor(name);
        syncAll(c.getSource());
        if (allow) ok(c, changed ? name + " can now edit the server scoreboard." : name + " could already edit it.");
        else ok(c, changed ? name + " can no longer edit the server scoreboard." : name + " was not an editor.");
        return 1;
    }

    private int listEditors(CommandContext<S> c) {
        List<String> e = ServerBoard.get().editors;
        ok(c, e.isEmpty() ? "Only operators can edit the server scoreboard." : "Editors (besides operators): " + String.join(", ", e));
        return 1;
    }

    private int set(CommandContext<S> c) {
        String option = StringArgumentType.getString(c, "option");
        String value = StringArgumentType.getString(c, "value");
        String err = ServerBoard.get().board.setOption(option, value);
        if (err != null) return fail(c, err);
        ServerBoard.save();
        syncAll(c.getSource());
        ok(c, option + " = " + ServerBoard.get().board.getOption(option));
        return 1;
    }

    private int get(CommandContext<S> c) {
        String option = StringArgumentType.getString(c, "option");
        String v = ServerBoard.get().board.getOption(option);
        if (v == null) return fail(c, "Unknown option: " + option);
        ok(c, option + " = " + v);
        return 1;
    }

    private int reset(CommandContext<S> c) {
        ServerBoard.get().board = new ScoreboardConfig();
        ServerBoard.save();
        syncAll(c.getSource());
        ok(c, "Server scoreboard reset to defaults.");
        return 1;
    }

    private int reload(CommandContext<S> c) {
        ServerBoard.reloadFromDisk();
        syncAll(c.getSource());
        ok(c, "Reloaded customscoreboard-server.json.");
        return 1;
    }
}
