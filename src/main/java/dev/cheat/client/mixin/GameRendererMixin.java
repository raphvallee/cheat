package dev.cheat.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.HurtCamEvent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void cheat$onHurtCam(CameraRenderState cameraState, PoseStack poseStack, CallbackInfo ci) {
        if (!Client.isReady() || !cameraState.entityRenderState.isLiving) return;
        if (Client.events().post(new HurtCamEvent(cameraState.entityRenderState.hurtTime)).isCancelled()) ci.cancel();
    }
}
