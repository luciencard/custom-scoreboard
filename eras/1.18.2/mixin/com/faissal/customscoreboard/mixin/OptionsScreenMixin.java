package com.faissal.customscoreboard.mixin;

import com.faissal.customscoreboard.client.Lang;
import com.faissal.customscoreboard.client.ScoreboardConfigScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the "Scoreboard..." button to the top-left corner of the vanilla Options screen. */
@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
    protected OptionsScreenMixin(Component title) { super(title); }

    @Inject(method = "init", at = @At("TAIL"))
    private void customscoreboard$addButton(CallbackInfo ci) {
        Screen self = this;
        addRenderableWidget(com.faissal.customscoreboard.client.ButtonCompat.builder(Lang.tr("button.options"),
                b -> this.minecraft.setScreen(new ScoreboardConfigScreen(self))).bounds(5, 5, 100, 20).build());
    }
}
