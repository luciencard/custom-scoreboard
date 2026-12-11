package com.faissal.customscoreboard.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Same API as com.faissal.customscoreboard.client.ButtonCompat.builder() from Minecraft 1.19.3+, for older versions. */
public final class ButtonCompat {
    private final Component text;
    private final Button.OnPress onPress;
    private int x, y, w = 150, h = 20;

    private ButtonCompat(Component text, Button.OnPress onPress) { this.text = text; this.onPress = onPress; }

    public static ButtonCompat builder(Component text, Button.OnPress onPress) { return new ButtonCompat(text, onPress); }

    public ButtonCompat bounds(int x, int y, int w, int h) { this.x = x; this.y = y; this.w = w; this.h = h; return this; }

    public ButtonCompat width(int w) { this.w = w; return this; }

    public Button build() { return new Button(x, y, w, h, text, onPress); }
}
