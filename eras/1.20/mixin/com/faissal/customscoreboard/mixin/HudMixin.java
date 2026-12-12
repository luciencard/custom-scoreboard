package com.faissal.customscoreboard.mixin;

import com.faissal.customscoreboard.client.ScoreboardHud;
import com.faissal.customscoreboard.config.ScoreboardConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class HudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void customscoreboard$render(GuiGraphics graphics, float partialTick, CallbackInfo ci) {
        if (!Minecraft.getInstance().options.hideGui) ScoreboardHud.renderInGame(graphics);
    }

    @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void customscoreboard$hideVanilla(GuiGraphics graphics, Objective objective, CallbackInfo ci) {
        ScoreboardConfig cfg = ScoreboardConfig.get();
        if (cfg.enabled && cfg.hideVanillaSidebar) ci.cancel();
    }
}
