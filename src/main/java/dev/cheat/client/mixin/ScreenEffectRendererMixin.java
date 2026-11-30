package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.RenderOverlayEvent;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * First-person screen effects, submitted on the render thread from {@code ScreenEffectRenderer.submit}.
 */
@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
    @Unique
    private static void cheat$overlay(RenderOverlayEvent.Overlay overlay, CallbackInfo ci) {
        if (Client.isReady() && Client.events().post(new RenderOverlayEvent(overlay)).isCancelled()) ci.cancel();
    }

    @Inject(method = "submitBlockSprite", at = @At("HEAD"), cancellable = true)
    private static void cheat$onBlockOverlay(CallbackInfo ci) {
        cheat$overlay(RenderOverlayEvent.Overlay.BLOCK, ci);
    }

    @Inject(method = "submitWater", at = @At("HEAD"), cancellable = true)
    private static void cheat$onWaterOverlay(CallbackInfo ci) {
        cheat$overlay(RenderOverlayEvent.Overlay.WATER, ci);
    }

    @Inject(method = "submitFire", at = @At("HEAD"), cancellable = true)
    private static void cheat$onFireOverlay(CallbackInfo ci) {
        cheat$overlay(RenderOverlayEvent.Overlay.FIRE, ci);
    }

    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
    private void cheat$onTotemAnimation(CallbackInfo ci) {
        cheat$overlay(RenderOverlayEvent.Overlay.TOTEM, ci);
    }
}
