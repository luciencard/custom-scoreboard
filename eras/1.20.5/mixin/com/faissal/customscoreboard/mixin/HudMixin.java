package com.faissal.customscoreboard.mixin;

import com.faissal.customscoreboard.client.ScoreboardHud;
import com.faissal.customscoreboard.config.ScoreboardConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class HudMixin {
    // 1.20.5/1.20.6: (GuiGraphics, float) - 1.21+: (GuiGraphics, DeltaTracker)
    @Inject(method = "renderScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void customscoreboard$render(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        ScoreboardHud.renderInGame(graphics);
        ScoreboardConfig cfg = ScoreboardConfig.get();
        if (cfg.enabled && cfg.hideVanillaSidebar) ci.cancel();
    }
}
