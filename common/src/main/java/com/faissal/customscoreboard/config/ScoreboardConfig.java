package com.faissal.customscoreboard.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.faissal.customscoreboard.CustomScoreboard;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** All user settings of the scoreboard. Saved as JSON in config/customscoreboard.json. */
public class ScoreboardConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path file;
    private static ScoreboardConfig instance = new ScoreboardConfig();

    public enum Anchor { TOP_LEFT, TOP_RIGHT, MIDDLE_LEFT, MIDDLE_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }
    public enum TitleAlign { LEFT, CENTER, RIGHT }

    // ---- General ----
    public boolean enabled = true;
    public String title = "My Scoreboard";
    public boolean hideVanillaSidebar = false;
    public boolean showLineNumbers = false;

    // ---- Lines ----
    public boolean showHealth = true;
    public boolean showHunger = true;
    public boolean showArmor = false;
    public boolean showXpLevel = true;
    public boolean showTotalXp = false;
    public boolean showDeaths = true;
    public boolean showMobKills = true;
    public boolean showPlayerKills = false;
    public boolean showCoords = false;
    public boolean showBiome = false;
    public boolean showDay = false;
    public boolean showTimePlayed = false;
    public boolean showFps = false;
    public boolean showPing = false;
    public boolean showBlocksMined = false;
    public boolean showDistance = false;
    public boolean showJumps = false;

    // ---- Appearance ----
    public int titleColor = 0xFFFFD54F;
    public int labelColor = 0xFFAAAAAA;
    public int valueColor = 0xFFFFFFFF;
    public int backgroundColor = 0x000000;
    public int backgroundOpacity = 50;  // 0-100 %
    public int titleBarOpacity = 70;    // 0-100 %
    public int accentColor = 0xFF4FC3F7;
    public boolean showAccentBar = true;
    public boolean textShadow = true;
    public boolean rainbowTitle = false;
    public boolean boldTitle = true;
    public TitleAlign titleAlign = TitleAlign.CENTER;
    public int scale = 100;             // 50-250 %
    public int padding = 4;             // px
    public int lineSpacing = 1;         // px
    public Anchor anchor = Anchor.MIDDLE_RIGHT;
    public int offsetX = 4;
    public int offsetY = 0;

    public static ScoreboardConfig get() { return instance; }

    public static void load(Path configDir) {
        file = configDir.resolve("customscoreboard.json");
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                ScoreboardConfig loaded = GSON.fromJson(r, ScoreboardConfig.class);
                if (loaded != null) instance = loaded;
            } catch (Exception e) {
                CustomScoreboard.LOGGER.warn("Could not read customscoreboard.json, using defaults", e);
            }
        }
        instance.sanitize();
        save();
    }

    public static void save() {
        if (file == null) return;
        try {
            Files.createDirectories(file.getParent());
            try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(instance, w);
            }
        } catch (Exception e) {
            CustomScoreboard.LOGGER.warn("Could not save customscoreboard.json", e);
        }
    }

    public static void reset() {
        instance = new ScoreboardConfig();
        save();
    }

    private void sanitize() {
        if (title == null) title = "";
        if (anchor == null) anchor = Anchor.MIDDLE_RIGHT;
        if (titleAlign == null) titleAlign = TitleAlign.CENTER;
        scale = clamp(scale, 50, 250);
        backgroundOpacity = clamp(backgroundOpacity, 0, 100);
        titleBarOpacity = clamp(titleBarOpacity, 0, 100);
        padding = clamp(padding, 0, 12);
        lineSpacing = clamp(lineSpacing, 0, 8);
        offsetX = clamp(offsetX, -400, 400);
        offsetY = clamp(offsetY, -400, 400);
    }

    private static int clamp(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }
}
