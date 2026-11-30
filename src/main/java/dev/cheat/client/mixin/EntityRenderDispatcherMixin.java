package dev.cheat.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.EntityRenderStateEvent;
import dev.cheat.client.event.events.EntitySubmitEvent;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method = "extractEntity", at = @At("RETURN"))
    private void cheat$onExtractEntity(Entity entity, float partialTicks, CallbackInfoReturnable<EntityRenderState> cir) {
        if (Client.hasListeners(EntityRenderStateEvent.class)) {
            Client.events().post(new EntityRenderStateEvent(entity, cir.getReturnValue(), partialTicks));
        }
    }

    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    private void cheat$onSubmitEntity(EntityRenderState state, CameraRenderState camera, double x, double y, double z,
                                      PoseStack poseStack, SubmitNodeCollector collector, CallbackInfo ci) {
        if (Client.hasListeners(EntitySubmitEvent.class) && Client.events().post(
                new EntitySubmitEvent(state, camera, x, y, z, poseStack, collector)).isCancelled()) {
            ci.cancel();
        }
    }
}
