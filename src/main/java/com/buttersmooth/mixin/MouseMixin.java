package com.buttersmooth.mixin;

import com.buttersmooth.core.SmoothingEngine;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Shadow
    private double cursorDeltaX;

    @Shadow
    private double cursorDeltaY;

    @Inject(method = "updateMouse", at = @At("HEAD"))
    private void buttersmooth$smoothMouseInput(double timeDelta, CallbackInfo ci) {
        double[] smoothed = SmoothingEngine.smoothMouseDelta(this.cursorDeltaX, this.cursorDeltaY);
        this.cursorDeltaX = smoothed[0];
        this.cursorDeltaY = smoothed[1];
    }
}
