package com.faissal.customscoreboard.mixin;

import com.faissal.customscoreboard.client.ScoreboardHud;
import com.faissal.customscoreboard.config.ScoreboardConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class HudMixin {
    @Inject(method = "extractScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void customscoreboard$render(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        ScoreboardHud.renderInGame(graphics);
        ScoreboardConfig cfg = ScoreboardConfig.get();
        if (cfg.enabled && cfg.hideVanillaSidebar) ci.cancel();
    }
}
