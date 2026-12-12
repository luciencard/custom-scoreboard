package com.faissal.customscoreboard.mixin;

import com.faissal.customscoreboard.client.Lang;
import com.faissal.customscoreboard.client.ScoreboardConfigScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Adds the "Scoreboard..." button to the vanilla Options screen, under the grid of buttons.
 * Plain Mixin only (no MixinExtras): older Forge versions do not ship it.
 */
@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
    protected OptionsScreenMixin(Component title) { super(title); }

    @ModifyArg(method = "init", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/layouts/HeaderAndFooterLayout;addToContents(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;"))
    private LayoutElement customscoreboard$addButton(LayoutElement grid) {
        Screen self = this;
        LinearLayout column = LinearLayout.vertical().spacing(4);
        column.defaultCellSetting().alignHorizontallyCenter();
        column.addChild(grid);
        column.addChild(Button.builder(Lang.tr("button.options"),
                b -> this.minecraft.setScreen(new ScoreboardConfigScreen(self))).width(310).build());
        return column;
    }
}
