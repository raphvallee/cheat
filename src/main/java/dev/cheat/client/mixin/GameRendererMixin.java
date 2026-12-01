package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.AspectRatioEvent;
import dev.cheat.client.event.events.HurtCamEvent;
import dev.cheat.client.event.events.ViewBobEvent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.state.level.CameraEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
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

    // ---------------------------------------------------------------- view bobbing (ViewBobEvent)

    @WrapOperation(method = "renderLevel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private void cheat$onWorldBob(GameRenderer self, CameraRenderState cameraState, PoseStack poseStack,
                                  Operation<Void> original) {
        cheat$bob(ViewBobEvent.Target.WORLD, self, cameraState, poseStack, original);
    }

    @WrapOperation(method = "renderItemInHand", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private void cheat$onHandBob(GameRenderer self, CameraRenderState cameraState, PoseStack poseStack,
                                 Operation<Void> original) {
        cheat$bob(ViewBobEvent.Target.HAND, self, cameraState, poseStack, original);
    }

    /**
     * A changed amplitude is written into the render state for the call and restored after it.
     */
    @Unique
    private static void cheat$bob(ViewBobEvent.Target target, GameRenderer self, CameraRenderState cameraState,
                                  PoseStack poseStack, Operation<Void> original) {
        if (!Client.isReady()) {
            original.call(self, cameraState, poseStack);
            return;
        }
        CameraEntityRenderState entityState = cameraState.entityRenderState;
        float bob = entityState.bob;
        ViewBobEvent event = Client.events().post(new ViewBobEvent(target, bob));
        if (event.isCancelled()) return;
        entityState.bob = event.getBob();
        original.call(self, cameraState, poseStack);
        entityState.bob = bob;
    }

    // ---------------------------------------------------------------- hand projection (AspectRatioEvent)

    @WrapOperation(method = "render3dHud", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/Projection;setupPerspective(FFFFF)V"))
    private void cheat$onHandAspect(Projection projection, float zNear, float zFar, float fov, float width, float height,
                                    Operation<Void> original) {
        if (Client.isReady() && height > 0) {
            width = Client.events().post(new AspectRatioEvent(AspectRatioEvent.Target.HAND, width / height)).getRatio() * height;
        }
        original.call(projection, zNear, zFar, fov, width, height);
    }
}
