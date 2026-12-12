package com.faissal.customscoreboard.client;

import com.faissal.customscoreboard.server.ClientServerState;

import com.faissal.customscoreboard.config.ScoreboardConfig;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** The "Scoreboard..." settings screen, reachable from Options. */
public class ScoreboardConfigScreen extends Screen {
    private static final int[] PALETTE = {
            0xFFFFFF, 0xAAAAAA, 0x555555, 0x000000, 0xFF5555, 0xAA0000, 0xFFAA00, 0xFFD54F,
            0xFFFF55, 0x55FF55, 0x00AA00, 0x55FFFF, 0x4FC3F7, 0x5555FF, 0xFF55FF, 0xAA00AA
    };
    private static final String[] PALETTE_NAMES = {
            "White", "Gray", "Dark Gray", "Black", "Red", "Dark Red", "Gold", "Amber",
            "Yellow", "Green", "Dark Green", "Aqua", "Sky", "Blue", "Pink", "Purple"
    };

    private enum Tab { GENERAL, LINES, APPEARANCE, BORDER, POSITION }

    private final Screen parent;
    private Tab tab = Tab.GENERAL;
    private int previewX;

    public ScoreboardConfigScreen(Screen parent) {
        super(Lang.tr("screen.title"));
        this.parent = parent;
    }

    private static net.minecraft.network.chat.MutableComponent t(String key) { return Lang.tr(key); }

    @Override
    protected void init() {
        ScoreboardConfig cfg = ScoreboardConfig.get();

        // ---- tabs ----
        Tab[] tabs = Tab.values();
        int tabW = 70;
        int tabsX = 8;
        for (int i = 0; i < tabs.length; i++) {
            Tab tb = tabs[i];
            Button b = com.faissal.customscoreboard.client.ButtonCompat.builder(t("tab." + tb.name().toLowerCase(Locale.ROOT)), btn -> {
                tab = tb;
                this.init(this.minecraft, this.width, this.height);
            }).bounds(tabsX + i * (tabW + 2), 24, tabW, 20).build();
            b.active = tb != tab;
            addRenderableWidget(b);
        }

        int colW = 150;
        int x0 = 8, x1 = x0 + colW + 4;
        int y = 52;
        int step = 22;
        previewX = x1 + colW + 14;

        switch (tab) {
            case GENERAL -> {
                addRenderableWidget(toggle(x0, y, colW, "option.enabled", cfg.enabled, v -> cfg.enabled = v));
                EditBox title = new EditBox(this.font, x1, y, colW, 20, t("option.title"));
                title.setMaxLength(48);
                title.setValue(cfg.title);
                title.setResponder(s -> cfg.title = s);
                                addRenderableWidget(title);
                y += step;
                addRenderableWidget(toggle(x0, y, colW, "option.hideVanilla", cfg.hideVanillaSidebar, v -> cfg.hideVanillaSidebar = v));
                addRenderableWidget(toggle(x1, y, colW, "option.lineNumbers", cfg.showLineNumbers, v -> cfg.showLineNumbers = v));
                y += step;
                addRenderableWidget(toggle(x0, y, colW, "option.bold", cfg.boldTitle, v -> cfg.boldTitle = v));
                addRenderableWidget(toggle(x1, y, colW, "option.rainbow", cfg.rainbowTitle, v -> cfg.rainbowTitle = v));
                y += step * 2;
                addRenderableWidget(com.faissal.customscoreboard.client.ButtonCompat.builder(t("option.reset"), b -> {
                    ScoreboardConfig.reset();
                    this.init(this.minecraft, this.width, this.height);
                }).bounds(x0, y, colW, 20).build());
            }
            case LINES -> {
                int w3 = 100;
                String[] keys = {"health", "hunger", "armor", "xpLevel", "totalXp", "deaths", "mobKills", "playerKills",
                        "blocksMined", "distance", "jumps", "timePlayed", "coords", "biome", "day", "fps", "ping"};
                for (int i = 0; i < keys.length; i++) {
                    String k = keys[i];
                    int cx = x0 + (i % 3) * (w3 + 4);
                    int cy = y + (i / 3) * step;
                    addRenderableWidget(toggle(cx, cy, w3, "line." + k, getLine(cfg, k), v -> setLine(cfg, k, v)));
                }
                previewX = x0 + 3 * (w3 + 4) + 10;
            }
            case APPEARANCE -> {
                colorRow(x0, y, 140, "option.titleColor", () -> cfg.titleColor, v -> cfg.titleColor = v); y += step;
                colorRow(x0, y, 140, "option.labelColor", () -> cfg.labelColor, v -> cfg.labelColor = v); y += step;
                colorRow(x0, y, 140, "option.valueColor", () -> cfg.valueColor, v -> cfg.valueColor = v); y += step;
                colorRow(x0, y, 140, "option.backgroundColor", () -> cfg.backgroundColor, v -> cfg.backgroundColor = v); y += step;
                colorRow(x0, y, 140, "option.accentColor", () -> cfg.accentColor, v -> cfg.accentColor = v); y += step;
                int sy = 52;
                addRenderableWidget(new IntSlider(x0 + 202, sy, colW, "option.bgOpacity", 0, 100, "%", () -> cfg.backgroundOpacity, v -> cfg.backgroundOpacity = v)); sy += step;
                addRenderableWidget(new IntSlider(x0 + 202, sy, colW, "option.titleOpacity", 0, 100, "%", () -> cfg.titleBarOpacity, v -> cfg.titleBarOpacity = v)); sy += step;
                addRenderableWidget(toggle(x0 + 202, sy, colW, "option.shadow", cfg.textShadow, v -> cfg.textShadow = v)); sy += step;
                addRenderableWidget(toggle(x0 + 202, sy, colW, "option.accentBar", cfg.showAccentBar, v -> cfg.showAccentBar = v)); sy += step;
                addRenderableWidget(CycleButton.<ScoreboardConfig.TitleAlign>builder(
                                a -> t("align." + a.name().toLowerCase(Locale.ROOT)))
                        .withInitialValue(cfg.titleAlign)
                        .withValues(ScoreboardConfig.TitleAlign.values())
                        .create(x0 + 202, sy, colW, 20, t("option.titleAlign"), (b, v) -> cfg.titleAlign = v));
                previewX = x0 + 202 + colW + 12;
            }
            case BORDER -> {
                addRenderableWidget(toggle(x0, y, colW, "option.border", cfg.showBorder, v -> cfg.showBorder = v));
                addRenderableWidget(toggle(x1, y, colW, "option.borderRainbow", cfg.rainbowBorder, v -> cfg.rainbowBorder = v));
                y += step;
                colorRow(x0, y, 140, "option.borderColor", () -> cfg.borderColor, v -> cfg.borderColor = v);
                y += step;
                addRenderableWidget(new IntSlider(x0, y, colW, "option.borderSize", 1, 4, "px", () -> cfg.borderThickness, v -> cfg.borderThickness = v));
                addRenderableWidget(new IntSlider(x1, y, colW, "option.borderOpacity", 0, 100, "%", () -> cfg.borderOpacity, v -> cfg.borderOpacity = v));
                y += step;
                addRenderableWidget(CycleButton.<ScoreboardConfig.BorderStyle>builder(
                                a -> t("border." + a.name().toLowerCase(Locale.ROOT)))
                        .withInitialValue(cfg.borderStyle)
                        .withValues(ScoreboardConfig.BorderStyle.values())
                        .create(x0, y, colW, 20, t("option.borderStyle"), (b, v) -> cfg.borderStyle = v));
            }
            case POSITION -> {
                addRenderableWidget(CycleButton.<ScoreboardConfig.Anchor>builder(
                                a -> t("anchor." + a.name().toLowerCase(Locale.ROOT)))
                        .withInitialValue(cfg.anchor)
                        .withValues(ScoreboardConfig.Anchor.values())
                        .create(x0, y, colW * 2 + 4, 20, t("option.anchor"), (b, v) -> cfg.anchor = v));
                y += step;
                addRenderableWidget(new IntSlider(x0, y, colW, "option.scale", 50, 250, "%", () -> cfg.scale, v -> cfg.scale = v));
                addRenderableWidget(new IntSlider(x1, y, colW, "option.padding", 0, 12, "px", () -> cfg.padding, v -> cfg.padding = v));
                y += step;
                addRenderableWidget(new IntSlider(x0, y, colW, "option.offsetX", -200, 200, "px", () -> cfg.offsetX, v -> cfg.offsetX = v));
                addRenderableWidget(new IntSlider(x1, y, colW, "option.offsetY", -200, 200, "px", () -> cfg.offsetY, v -> cfg.offsetY = v));
                y += step;
                addRenderableWidget(new IntSlider(x0, y, colW, "option.spacing", 0, 8, "px", () -> cfg.lineSpacing, v -> cfg.lineSpacing = v));
            }
        }

        // Server mode: a player who may not edit the server scoreboard only gets to look at it
        if (ClientServerState.managed && !ClientServerState.canEdit) {
            for (Object child : children()) {
                if (child instanceof net.minecraft.client.gui.components.AbstractWidget) ((net.minecraft.client.gui.components.AbstractWidget) child).active = false;
            }
            if (ClientServerState.playersCanHide) {
                final ScoreboardConfig own = ClientServerState.localConfig();
                addRenderableWidget(toggle(this.width / 2 - 100, this.height - 52, 200, "server.show", own.enabled, v -> {
                    own.enabled = v;
                    ScoreboardConfig.save();
                }));
            }
        }

        addRenderableWidget(com.faissal.customscoreboard.client.ButtonCompat.builder(new TranslatableComponent("gui.done"), b -> onClose())
                .bounds(this.width / 2 - 100, this.height - 26, 200, 20).build());
    }

    private void colorRow(int x, int y, int w, String key, IntSupplier get, IntConsumer set) {
        int current = get.getAsInt() & 0xFFFFFF;
        Integer[] values = new Integer[PALETTE.length];
        int startIdx = -1;
        for (int i = 0; i < PALETTE.length; i++) {
            values[i] = i;
            if (PALETTE[i] == current) startIdx = i;
        }
        EditBox hex = new EditBox(this.font, x + w + 4, y, 52, 20, new TextComponent("hex"));
        hex.setMaxLength(7);
        hex.setValue(String.format("#%06X", current));
        CycleButton<Integer> cycle = CycleButton.<Integer>builder(
                        i -> new TextComponent("██ ").withStyle(st -> st.withColor(PALETTE[i])).append(new TextComponent(PALETTE_NAMES[i]).withStyle(st -> st.withColor(0xFFFFFF))))
                .withInitialValue(startIdx < 0 ? 0 : startIdx)
                .withValues(values)
                .create(x, y, w, 20, t(key), (b, i) -> {
                    set.accept(PALETTE[i]);
                    hex.setValue(String.format("#%06X", PALETTE[i]));
                });
        hex.setResponder(s -> {
            String v = s.startsWith("#") ? s.substring(1) : s;
            if (v.length() == 6) {
                try { set.accept(Integer.parseInt(v, 16)); } catch (NumberFormatException ignored) {}
            }
        });
        addRenderableWidget(cycle);
        addRenderableWidget(hex);
    }

    private static CycleButton<Boolean> toggle(int x, int y, int w, String key, boolean value, Consumer<Boolean> set) {
        return CycleButton.onOffBuilder(value).create(x, y, w, 20, t(key), (b, v) -> set.accept(v));
    }

    private static boolean getLine(ScoreboardConfig c, String k) {
        return switch (k) {
            case "health" -> c.showHealth; case "hunger" -> c.showHunger; case "armor" -> c.showArmor;
            case "xpLevel" -> c.showXpLevel; case "totalXp" -> c.showTotalXp; case "deaths" -> c.showDeaths;
            case "mobKills" -> c.showMobKills; case "playerKills" -> c.showPlayerKills; case "blocksMined" -> c.showBlocksMined;
            case "distance" -> c.showDistance; case "jumps" -> c.showJumps; case "timePlayed" -> c.showTimePlayed;
            case "coords" -> c.showCoords; case "biome" -> c.showBiome; case "day" -> c.showDay;
            case "fps" -> c.showFps; case "ping" -> c.showPing; default -> false;
        };
    }

    private static void setLine(ScoreboardConfig c, String k, boolean v) {
        switch (k) {
            case "health" -> c.showHealth = v; case "hunger" -> c.showHunger = v; case "armor" -> c.showArmor = v;
            case "xpLevel" -> c.showXpLevel = v; case "totalXp" -> c.showTotalXp = v; case "deaths" -> c.showDeaths = v;
            case "mobKills" -> c.showMobKills = v; case "playerKills" -> c.showPlayerKills = v; case "blocksMined" -> c.showBlocksMined = v;
            case "distance" -> c.showDistance = v; case "jumps" -> c.showJumps = v; case "timePlayed" -> c.showTimePlayed = v;
            case "coords" -> c.showCoords = v; case "biome" -> c.showBiome = v; case "day" -> c.showDay = v;
            case "fps" -> c.showFps = v; case "ping" -> c.showPing = v; default -> {}
        }
    }

    @Override
    public void render(PoseStack g, int mouseX, int mouseY, float delta) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, delta);
        drawCenteredString(g, this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);

        // live preview
        ScoreboardConfig cfg = ScoreboardConfig.get();
        Minecraft mc = Minecraft.getInstance();
        List<ScoreboardHud.Line> lines = mc.player != null ? ScoreboardHud.collectLines(mc, cfg) : ScoreboardHud.sampleLines(cfg);
        int px = Math.min(previewX, this.width - 60);
        this.font.drawShadow(g, t("preview"), px, 40, 0xFFAAAAAA);
        if (ClientServerState.managed) {
            this.font.drawShadow(g, t(ClientServerState.canEdit ? "server.editing" : "server.locked"), 10, this.height - 64, ClientServerState.canEdit ? 0xFF55FF55 : 0xFFFFAA00);
        }
        if (cfg.enabled) {
            ScoreboardHud.draw(g, this.font, cfg, lines, this.width, this.height, new int[]{px, 52});
        }
    }

    @Override
    public void onClose() {
        if (ClientServerState.managed) ClientServerState.sendEdit(); // the server checks the permission again
        else ScoreboardConfig.save();
        this.minecraft.setScreen(parent);
    }

    /** Simple integer slider. */
    private static final class IntSlider extends AbstractSliderButton {
        private final String key;
        private final int min, max;
        private final String unit;
        private final IntConsumer set;

        IntSlider(int x, int y, int w, String key, int min, int max, String unit, IntSupplier get, IntConsumer set) {
            super(x, y, w, 20, TextComponent.EMPTY, (get.getAsInt() - min) / (double) (max - min));
            this.key = key; this.min = min; this.max = max; this.unit = unit; this.set = set;
            updateMessage();
        }

        private int intValue() { return (int) Math.round(min + value * (max - min)); }

        @Override
        protected void updateMessage() {
            setMessage(t(key).copy().append(": " + intValue() + unit));
        }

        @Override
        protected void applyValue() { set.accept(intValue()); }
    }
}
