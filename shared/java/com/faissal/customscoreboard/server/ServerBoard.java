package com.faissal.customscoreboard.server;

import com.faissal.customscoreboard.config.ScoreboardConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Server mode: the server owns one scoreboard and pushes it to every player who has the mod.
 * Operators always control it; they can also let chosen players edit it.
 * Saved as JSON in config/customscoreboard-server.json. Pure Java: no Minecraft classes here.
 */
public final class ServerBoard {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path file;
    private static ServerBoard instance = new ServerBoard();

    /** When true, every player sees the server's scoreboard instead of their own. */
    public boolean enforced = false;
    /** When true, players may still hide the scoreboard for themselves (but not change it). */
    public boolean playersCanHide = true;
    /** Names of the players (besides operators) who may edit the server scoreboard. Lower case. */
    public List<String> editors = new ArrayList<>();
    /** The scoreboard shown to everyone when {@link #enforced} is on. */
    public ScoreboardConfig board = new ScoreboardConfig();

    public static ServerBoard get() { return instance; }

    public static void load(Path configDir) {
        file = configDir.resolve("customscoreboard-server.json");
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                ServerBoard loaded = GSON.fromJson(r, ServerBoard.class);
                if (loaded != null) instance = loaded;
            } catch (Exception e) {
                // keep defaults; the file is rewritten below
            }
        }
        if (instance.editors == null) instance.editors = new ArrayList<>();
        if (instance.board == null) instance.board = new ScoreboardConfig();
        instance.board.sanitize();
        save();
    }

    /** Reads the file again (after it was edited by hand). */
    public static void reloadFromDisk() {
        if (file != null) load(file.getParent());
    }

    public static void save() {
        if (file == null) return;
        try {
            Files.createDirectories(file.getParent());
            try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(instance, w);
            }
        } catch (Exception ignored) {
        }
    }

    public boolean isEditor(String playerName) {
        return editors.contains(playerName.toLowerCase(Locale.ROOT));
    }

    /** @return false if the player was already allowed. */
    public boolean addEditor(String playerName) {
        String n = playerName.toLowerCase(Locale.ROOT);
        if (editors.contains(n)) return false;
        editors.add(n);
        save();
        return true;
    }

    /** @return false if the player was not allowed. */
    public boolean removeEditor(String playerName) {
        boolean removed = editors.remove(playerName.toLowerCase(Locale.ROOT));
        if (removed) save();
        return removed;
    }

    /** True if this player may change the server scoreboard. */
    public boolean canEdit(String playerName, boolean isOperator) {
        return isOperator || isEditor(playerName);
    }

    /** What is sent to a player: {@code enforced}, {@code canEdit}, {@code playersCanHide} and the board. */
    public String syncJson(boolean canEdit) {
        SyncData d = new SyncData();
        d.enforced = enforced;
        d.canEdit = canEdit;
        d.playersCanHide = playersCanHide;
        d.board = board;
        return GSON.toJson(d);
    }

    public static SyncData readSync(String json) {
        SyncData d = GSON.fromJson(json, SyncData.class);
        if (d == null) d = new SyncData();
        if (d.board == null) d.board = new ScoreboardConfig();
        d.board.sanitize();
        return d;
    }

    /** Data sent from the server to a player. */
    public static final class SyncData {
        public boolean enforced;
        public boolean canEdit;
        public boolean playersCanHide = true;
        public ScoreboardConfig board;
    }
}
