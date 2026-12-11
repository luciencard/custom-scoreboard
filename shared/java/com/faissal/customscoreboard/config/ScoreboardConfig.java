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
    public enum BorderStyle { SQUARE, ROUNDED }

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

    // ---- Border ----
    public boolean showBorder = false;
    public int borderColor = 0xFFFFFF;
    public int borderOpacity = 100;     // 0-100 %
    public int borderThickness = 1;     // 1-4 px
    public boolean rainbowBorder = false;
    public BorderStyle borderStyle = BorderStyle.SQUARE;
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
                // while a server imposes its board, keep the player's own settings on disk
                GSON.toJson(com.faissal.customscoreboard.server.ClientServerState.localConfig(), w);
            }
        } catch (Exception e) {
            CustomScoreboard.LOGGER.warn("Could not save customscoreboard.json", e);
        }
    }

    public static void reset() {
        instance = new ScoreboardConfig();
        save();
    }

    public void sanitize() {
        if (title == null) title = "";
        if (anchor == null) anchor = Anchor.MIDDLE_RIGHT;
        if (titleAlign == null) titleAlign = TitleAlign.CENTER;
        if (borderStyle == null) borderStyle = BorderStyle.SQUARE;
        borderOpacity = clamp(borderOpacity, 0, 100);
        borderThickness = clamp(borderThickness, 1, 4);
        scale = clamp(scale, 50, 250);
        backgroundOpacity = clamp(backgroundOpacity, 0, 100);
        titleBarOpacity = clamp(titleBarOpacity, 0, 100);
        padding = clamp(padding, 0, 12);
        lineSpacing = clamp(lineSpacing, 0, 8);
        offsetX = clamp(offsetX, -400, 400);
        offsetY = clamp(offsetY, -400, 400);
    }

    // ---- helpers used by the server mode (commands and sync) ----

    public String toJson() { return GSON.toJson(this); }

    public static ScoreboardConfig fromJson(String json) {
        ScoreboardConfig c = GSON.fromJson(json, ScoreboardConfig.class);
        if (c == null) c = new ScoreboardConfig();
        c.sanitize();
        return c;
    }

    /** Replaces the active settings (used when the server sends its board). Not saved to disk. */
    public static void setActive(ScoreboardConfig c) { instance = c; }

    /** Names of all settings that can be changed with a command. */
    public static java.util.List<String> optionNames() {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (java.lang.reflect.Field f : ScoreboardConfig.class.getFields()) {
            if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())) out.add(f.getName());
        }
        return out;
    }

    /** Changes one setting from text ("true", "50", "#FF0000", "TOP_LEFT"...). Returns an error message or null. */
    public String setOption(String name, String value) {
        try {
            java.lang.reflect.Field f = ScoreboardConfig.class.getField(name);
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) return "Unknown option: " + name;
            Class<?> t = f.getType();
            if (t == boolean.class) {
                if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) return "Expected true or false";
                f.setBoolean(this, Boolean.parseBoolean(value));
            } else if (t == int.class) {
                String v = value.trim();
                boolean color = name.toLowerCase(java.util.Locale.ROOT).contains("color");
                if (v.startsWith("#")) f.setInt(this, Integer.parseInt(v.substring(1), 16));
                else if (color && v.length() == 6 && v.matches("[0-9a-fA-F]+")) f.setInt(this, Integer.parseInt(v, 16));
                else f.setInt(this, Integer.parseInt(v));
            } else if (t == String.class) {
                f.set(this, value);
            } else if (t.isEnum()) {
                Object found = null;
                for (Object e : t.getEnumConstants()) if (((Enum<?>) e).name().equalsIgnoreCase(value)) found = e;
                if (found == null) return "Expected one of " + java.util.Arrays.toString(t.getEnumConstants());
                f.set(this, found);
            } else return "Option can not be changed: " + name;
            sanitize();
            return null;
        } catch (NoSuchFieldException e) {
            return "Unknown option: " + name;
        } catch (NumberFormatException e) {
            return "Not a number: " + value;
        } catch (IllegalAccessException e) {
            return "Option can not be changed: " + name;
        }
    }

    /** Current value of a setting, as text. */
    public String getOption(String name) {
        try {
            Object v = ScoreboardConfig.class.getField(name).get(this);
            if (v instanceof Integer && name.toLowerCase(java.util.Locale.ROOT).contains("color"))
                return String.format("#%06X", ((Integer) v) & 0xFFFFFF);
            return String.valueOf(v);
        } catch (Exception e) {
            return null;
        }
    }

    private static int clamp(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }
}
