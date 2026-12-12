package com.faissal.customscoreboard.client;

import com.faissal.customscoreboard.config.ScoreboardConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.stats.Stats;
import net.minecraft.stats.StatsCounter;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/** Draws the custom scoreboard on the HUD (and in the config screen preview). */
public final class ScoreboardHud {
    private ScoreboardHud() {}

    private static long lastStatsRequest = 0;

    public static final class Line {
        private final String label, value;
        public Line(String label, String value) { this.label = label; this.value = value; }
        public String label() { return label; }
        public String value() { return value; }
    }

    /** Called every frame from the HUD mixin. */
    public static void renderInGame(PoseStack g) {
        ScoreboardConfig cfg = ScoreboardConfig.get();
        Minecraft mc = Minecraft.getInstance();
        if (!cfg.enabled || mc.player == null || mc.level == null) return;
        // server mode: the player may hide the server scoreboard for themselves if the server allows it
        if (com.faissal.customscoreboard.server.ClientServerState.managed && com.faissal.customscoreboard.server.ClientServerState.playersCanHide
                && !com.faissal.customscoreboard.server.ClientServerState.localConfig().enabled) return;
        if (mc.screen instanceof ScoreboardConfigScreen) return;
        requestStatsIfNeeded(mc, cfg);
        List<Line> lines = collectLines(mc, cfg);
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        draw(g, mc.font, cfg, lines, sw, sh, null);
    }

    /**
     * Draws the board. When {@code forcedPos} is non-null (preview), the board is drawn with its
     * top-left corner at that position instead of the configured anchor.
     */
    public static int[] draw(PoseStack g, Font font, ScoreboardConfig cfg, List<Line> lines,
                             int screenW, int screenH, int[] forcedPos) {
        float scale = cfg.scale / 100f;
        int pad = cfg.padding;
        int lh = font.lineHeight + cfg.lineSpacing;
        String title = cfg.title == null ? "" : cfg.title;
        boolean hasTitle = !title.trim().isEmpty();
        Component titleComp = hasTitle ? styledTitle(cfg, title) : TextComponent.EMPTY;

        // ---- measure ----
        int contentW = hasTitle ? font.width(titleComp) : 0;
        for (int i = 0; i < lines.size(); i++) {
            Line l = lines.get(i);
            int w = font.width(prefix(cfg, i) + l.label() + ": ") + font.width(l.value());
            contentW = Math.max(contentW, w);
        }
        int accentW = cfg.showAccentBar ? 2 : 0;
        int boxW = contentW + pad * 2 + accentW + 4;
        int titleH = hasTitle ? font.lineHeight + pad * 2 - 1 : 0;
        int bodyH = lines.size() * lh + (lines.isEmpty() ? 0 : pad * 2 - cfg.lineSpacing);
        int boxH = titleH + bodyH;
        if (boxH == 0) return new int[]{0, 0, 0, 0};

        // ---- position (in scaled units) ----
        int sw = (int) (screenW / scale);
        int sh = (int) (screenH / scale);
        int x, y;
        if (forcedPos != null) {
            x = (int) (forcedPos[0] / scale);
            y = (int) (forcedPos[1] / scale);
        } else {
            int ox = (int) (cfg.offsetX / scale);
            int oy = (int) (cfg.offsetY / scale);
            switch (cfg.anchor) {
                case TOP_LEFT: { x = ox; y = oy + 2; break; }
                case TOP_RIGHT: { x = sw - boxW - ox; y = oy + 2; break; }
                case MIDDLE_LEFT: { x = ox; y = (sh - boxH) / 2 + oy; break; }
                case BOTTOM_LEFT: { x = ox; y = sh - boxH - oy - 2; break; }
                case BOTTOM_RIGHT: { x = sw - boxW - ox; y = sh - boxH - oy - 2; break; }
                default: { x = sw - boxW - ox; y = (sh - boxH) / 2 + oy; }
            }
        }

        g.pushPose();
        g.scale(scale, scale, 1f);

        int bg = cfg.backgroundColor & 0xFFFFFF;
        int bodyAlpha = Math.round(cfg.backgroundOpacity * 2.55f);
        int titleAlpha = Math.round(cfg.titleBarOpacity * 2.55f);

        // title bar
        if (hasTitle) {
            GuiComponent.fill(g, x, y, x + boxW, y + titleH, (titleAlpha << 24) | bg);
            int tw = font.width(titleComp);
            int tx;
            if (cfg.titleAlign == ScoreboardConfig.TitleAlign.LEFT) tx = x + pad + accentW + 2;
            else if (cfg.titleAlign == ScoreboardConfig.TitleAlign.RIGHT) tx = x + boxW - pad - tw;
            else tx = x + (boxW - tw) / 2 + accentW / 2;
            text(g, font, titleComp, tx, y + pad, rgbaTitle(cfg), cfg.textShadow);
        }
        // body
        int by = y + titleH;
        if (!lines.isEmpty()) {
            GuiComponent.fill(g, x, by, x + boxW, y + boxH, (bodyAlpha << 24) | bg);
        }
        if (cfg.showAccentBar) {
            GuiComponent.fill(g, x, y, x + accentW, y + boxH, 0xFF000000 | cfg.accentColor);
        }
        int ty = by + pad;
        for (int i = 0; i < lines.size(); i++) {
            Line l = lines.get(i);
            String left = prefix(cfg, i) + l.label() + ": ";
            text(g, font, left, x + pad + accentW + 2, ty, 0xFF000000 | cfg.labelColor, cfg.textShadow);
            int vw = font.width(l.value());
            text(g, font, l.value(), x + boxW - pad - vw, ty, 0xFF000000 | cfg.valueColor, cfg.textShadow);
            ty += lh;
        }
        if (cfg.showBorder) drawBorder(g, cfg, x, y, boxW, boxH);
        g.popPose();
        return new int[]{(int) (x * scale), (int) (y * scale), (int) (boxW * scale), (int) (boxH * scale)};
    }

    /** Draws the outline around the board ({@code t} px thick, outside the box). */
    private static void drawBorder(PoseStack g, ScoreboardConfig cfg, int x, int y, int w, int h) {
        int t = cfg.borderThickness;
        int rgb = cfg.rainbowBorder ? rainbow(1500L) : cfg.borderColor & 0xFFFFFF;
        int c = (Math.round(cfg.borderOpacity * 2.55f) << 24) | rgb;
        int r = cfg.borderStyle == ScoreboardConfig.BorderStyle.ROUNDED ? t : 0; // corners left empty
        GuiComponent.fill(g, x - t + r, y - t, x + w + t - r, y, c);          // top
        GuiComponent.fill(g, x - t + r, y + h, x + w + t - r, y + h + t, c);  // bottom
        GuiComponent.fill(g, x - t, y, x, y + h, c);                          // left
        GuiComponent.fill(g, x + w, y, x + w + t, y + h, c);                  // right
    }

    private static int rainbow(long offsetMs) {
        float hue = ((System.currentTimeMillis() + offsetMs) % 4000L) / 4000f;
        return Mth.hsvToRgb(hue, 0.75f, 1f);
    }

    private static void text(PoseStack g, Font font, Component c, int x, int y, int color, boolean shadow) {
        if (shadow) font.drawShadow(g, c, x, y, color); else font.draw(g, c, x, y, color);
    }

    private static void text(PoseStack g, Font font, String s, int x, int y, int color, boolean shadow) {
        if (shadow) font.drawShadow(g, s, x, y, color); else font.draw(g, s, x, y, color);
    }

    /** Old versions have no getFps(): read the number at the start of the F3 fps text. */
    private static String fps(Minecraft mc) {
        String s = mc.fpsString == null ? "" : mc.fpsString;
        int i = 0;
        while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
        return i == 0 ? "?" : s.substring(0, i);
    }

    private static String prefix(ScoreboardConfig cfg, int i) {
        return cfg.showLineNumbers ? (i + 1) + ". " : "";
    }

    private static Component styledTitle(ScoreboardConfig cfg, String title) {
        net.minecraft.network.chat.MutableComponent c = new TextComponent(title);
        if (cfg.boldTitle) c = c.withStyle(s -> s.withBold(true));
        return c;
    }

    private static int rgbaTitle(ScoreboardConfig cfg) {
        if (cfg.rainbowTitle) return 0xFF000000 | rainbow(0L);
        return 0xFF000000 | cfg.titleColor;
    }

    private static void requestStatsIfNeeded(Minecraft mc, ScoreboardConfig cfg) {
        boolean needsStats = cfg.showDeaths || cfg.showMobKills || cfg.showPlayerKills || cfg.showTimePlayed
                || cfg.showBlocksMined || cfg.showDistance || cfg.showJumps;
        if (!needsStats || mc.getConnection() == null) return;
        long now = System.currentTimeMillis();
        if (now - lastStatsRequest > 3000) {
            lastStatsRequest = now;
            mc.getConnection().send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.REQUEST_STATS));
        }
    }

    private static String tr(String key) {
        return Lang.str("line." + key);
    }

    public static List<Line> collectLines(Minecraft mc, ScoreboardConfig cfg) {
        List<Line> out = new ArrayList<>();
        LocalPlayer p = mc.player;
        if (p == null) return sampleLines(cfg);
        StatsCounter stats = p.getStats();

        if (cfg.showHealth) out.add(new Line(tr("health"), String.format("%.1f / %.0f ❤", p.getHealth() / 2f, p.getMaxHealth() / 2f)));
        if (cfg.showHunger) out.add(new Line(tr("hunger"), p.getFoodData().getFoodLevel() + " / 20"));
        if (cfg.showArmor) out.add(new Line(tr("armor"), String.valueOf(p.getArmorValue())));
        if (cfg.showXpLevel) out.add(new Line(tr("xpLevel"), String.valueOf(p.experienceLevel)));
        if (cfg.showTotalXp) out.add(new Line(tr("totalXp"), String.valueOf(p.totalExperience)));
        if (cfg.showDeaths) out.add(new Line(tr("deaths"), String.valueOf(stats.getValue(Stats.CUSTOM, Stats.DEATHS))));
        if (cfg.showMobKills) out.add(new Line(tr("mobKills"), String.valueOf(stats.getValue(Stats.CUSTOM, Stats.MOB_KILLS))));
        if (cfg.showPlayerKills) out.add(new Line(tr("playerKills"), String.valueOf(stats.getValue(Stats.CUSTOM, Stats.PLAYER_KILLS))));
        if (cfg.showBlocksMined) {
            int total = 0;
            for (net.minecraft.stats.Stat<net.minecraft.world.level.block.Block> stat : Stats.BLOCK_MINED) total += stats.getValue(stat);
            out.add(new Line(tr("blocksMined"), String.valueOf(total)));
        }
        if (cfg.showDistance) {
            int cm = stats.getValue(Stats.CUSTOM, Stats.WALK_ONE_CM) + stats.getValue(Stats.CUSTOM, Stats.SPRINT_ONE_CM);
            out.add(new Line(tr("distance"), String.format("%.1f km", cm / 100000f)));
        }
        if (cfg.showJumps) out.add(new Line(tr("jumps"), String.valueOf(stats.getValue(Stats.CUSTOM, Stats.JUMP))));
        if (cfg.showTimePlayed) {
            int ticks = stats.getValue(Stats.CUSTOM, Stats.PLAY_ONE_MINUTE);
            int min = ticks / 1200;
            out.add(new Line(tr("timePlayed"), (min / 60) + "h " + (min % 60) + "m"));
        }
        if (cfg.showCoords) {
            BlockPos b = p.blockPosition();
            out.add(new Line(tr("coords"), b.getX() + " " + b.getY() + " " + b.getZ()));
        }
        if (cfg.showBiome && mc.level != null) {
            net.minecraft.resources.ResourceLocation id = mc.level.registryAccess().registryOrThrow(net.minecraft.core.Registry.BIOME_REGISTRY)
                    .getKey(mc.level.getBiome(p.blockPosition()));
            String biome = id == null ? "?" : new TranslatableComponent("biome." + id.getNamespace() + "." + id.getPath()).getString();
            out.add(new Line(tr("biome"), biome));
        }
        if (cfg.showDay && mc.level != null) out.add(new Line(tr("day"), String.valueOf(mc.level.getDayTime() / 24000L + 1)));
        if (cfg.showFps) out.add(new Line(tr("fps"), fps(mc)));
        if (cfg.showPing && mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(p.getUUID());
            out.add(new Line(tr("ping"), (info == null ? 0 : info.getLatency()) + " ms"));
        }
        return out;
    }

    /** Fake values used for the preview when no world is loaded (e.g. from the title screen). */
    public static List<Line> sampleLines(ScoreboardConfig cfg) {
        List<Line> out = new ArrayList<>();
        if (cfg.showHealth) out.add(new Line(tr("health"), "10.0 / 10 ❤"));
        if (cfg.showHunger) out.add(new Line(tr("hunger"), "18 / 20"));
        if (cfg.showArmor) out.add(new Line(tr("armor"), "12"));
        if (cfg.showXpLevel) out.add(new Line(tr("xpLevel"), "27"));
        if (cfg.showTotalXp) out.add(new Line(tr("totalXp"), "1395"));
        if (cfg.showDeaths) out.add(new Line(tr("deaths"), "3"));
        if (cfg.showMobKills) out.add(new Line(tr("mobKills"), "148"));
        if (cfg.showPlayerKills) out.add(new Line(tr("playerKills"), "5"));
        if (cfg.showBlocksMined) out.add(new Line(tr("blocksMined"), "2310"));
        if (cfg.showDistance) out.add(new Line(tr("distance"), "12.4 km"));
        if (cfg.showJumps) out.add(new Line(tr("jumps"), "4021"));
        if (cfg.showTimePlayed) out.add(new Line(tr("timePlayed"), "6h 42m"));
        if (cfg.showCoords) out.add(new Line(tr("coords"), "128 64 -340"));
        if (cfg.showBiome) out.add(new Line(tr("biome"), "Plains"));
        if (cfg.showDay) out.add(new Line(tr("day"), "42"));
        if (cfg.showFps) out.add(new Line(tr("fps"), "144"));
        if (cfg.showPing) out.add(new Line(tr("ping"), "32 ms"));
        return out;
    }
}
