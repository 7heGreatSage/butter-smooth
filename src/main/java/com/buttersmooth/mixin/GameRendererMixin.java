package com.buttersmooth.mixin;

import com.buttersmooth.core.SmoothingEngine;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "renderWorld", at = @At("HEAD"))
    private void buttersmooth$onRenderWorldHead(RenderTickCounter tickCounter, CallbackInfo ci) {
        SmoothingEngine.onFrameStart();
    }
}
