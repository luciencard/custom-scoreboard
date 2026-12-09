package com.faissal.customscoreboard.dev;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/** DEV ONLY (not in the released jar): records game frames while the file run/rec/REC exists. */
@Mixin(Gui.class)
public abstract class GuiRecordMixin {
    private static final ExecutorService IO = Executors.newFixedThreadPool(3);
    private static final AtomicInteger PENDING = new AtomicInteger();
    private static long lastFrame = 0;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void customscoreboard$record(DeltaTracker dt, boolean a, boolean b, CallbackInfo ci) {
        File dir = new File(Minecraft.getInstance().gameDirectory, "rec");
        if (!new File(dir, "REC").exists()) return;
        long now = System.currentTimeMillis();
        if (now - lastFrame < 66 || PENDING.get() > 6) return; // ~15 fps
        lastFrame = now;
        PENDING.incrementAndGet();
        Screenshot.takeScreenshot(Minecraft.getInstance().gameRenderer.mainRenderTarget(), 1, (NativeImage img) -> IO.submit(() -> {
            try (img) {
                img.writeToFile(new File(dir, "f" + now + ".png"));
            } catch (Exception ignored) {
            } finally {
                PENDING.decrementAndGet();
            }
        }));
    }
}
