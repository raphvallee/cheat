package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.FireworkBoostEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FireworkRocketEntity.class)
public abstract class FireworkRocketEntityMixin {
    /**
     * The boost of the entity the rocket is attached to. Rockets also tick on the server: only a boost of the
     * local player fires the event.
     */
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private void cheat$onBoost(LivingEntity entity, Vec3 velocity, Operation<Void> original) {
        if (Client.isReady() && entity instanceof LocalPlayer player && player == Minecraft.getInstance().player) {
            velocity = Client.events().post(new FireworkBoostEvent(player, (FireworkRocketEntity) (Object) this,
                    player.getDeltaMovement(), velocity)).getVelocity();
        }
        original.call(entity, velocity);
    }
}
