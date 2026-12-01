package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.AspectRatioEvent;
import dev.cheat.client.event.events.CameraClipEvent;
import dev.cheat.client.event.events.CameraSetupEvent;
import dev.cheat.client.event.events.FovEvent;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    private Entity entity;
    @Shadow
    private Vec3 position;
    @Shadow
    private float xRot;
    @Shadow
    private float yRot;

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Shadow
    protected abstract void setPosition(Vec3 position);

    /**
     * Between "copy the entity's view" and the third-person handling, which assigns {@code detached} first.
     */
    @Inject(method = "alignWithEntity", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/Camera;detached:Z", opcode = 181 /* PUTFIELD */))
    private void cheat$onCameraSetup(float partialTicks, CallbackInfo ci) {
        if (!Client.isReady() || entity == null) return;
        CameraSetupEvent event = Client.events().post(
                new CameraSetupEvent((Camera) (Object) this, entity, partialTicks, yRot, xRot, position));
        if (event.getYaw() != yRot || event.getPitch() != xRot) setRotation(event.getYaw(), event.getPitch());
        if (!event.getPosition().equals(position)) setPosition(event.getPosition());
    }

    @WrapOperation(method = "alignWithEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"))
    private float cheat$onCameraClip(Camera camera, float distance, Operation<Float> original) {
        if (!Client.isReady()) return original.call(camera, distance);
        CameraClipEvent event = Client.events().post(new CameraClipEvent(distance));
        return event.isClip() ? original.call(camera, event.getDistance()) : event.getDistance();
    }

    @WrapOperation(method = "update", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;setupPerspective(FFFFF)V"))
    private void cheat$onWorldAspect(Camera camera, float zNear, float zFar, float fov, float width, float height,
                                     Operation<Void> original) {
        if (Client.isReady() && height > 0) {
            width = Client.events().post(new AspectRatioEvent(AspectRatioEvent.Target.WORLD, width / height)).getRatio() * height;
        }
        original.call(camera, zNear, zFar, fov, width, height);
    }

    @ModifyReturnValue(method = "calculateFov", at = @At("RETURN"))
    private float cheat$onWorldFov(float fov) {
        return Client.isReady() ? Client.events().post(new FovEvent(FovEvent.Kind.WORLD, fov)).getFov() : fov;
    }

    @ModifyReturnValue(method = "calculateHudFov", at = @At("RETURN"))
    private float cheat$onHandFov(float fov) {
        return Client.isReady() ? Client.events().post(new FovEvent(FovEvent.Kind.HAND, fov)).getFov() : fov;
    }
}
