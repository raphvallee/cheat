package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.HitboxEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ProjectileUtil.class)
public abstract class ProjectileUtilMixin {
    /**
     * Shared with server-side code in singleplayer: only the client camera entity's pick fires the event.
     */
    @WrapOperation(method = "getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getPickRadius()F"))
    private static float cheat$onHitbox(Entity entity, Operation<Float> original, @Local(argsOnly = true) Entity except) {
        float margin = original.call(entity);
        if (!Client.hasListeners(HitboxEvent.class) || except != Minecraft.getInstance().getCameraEntity()) {
            return margin;
        }
        return Client.events().post(new HitboxEvent(entity, margin)).getMargin();
    }
}
