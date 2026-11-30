package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.MoveYawEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    /**
     * The yaw of the sprint-jump boost in {@code jumpFromGround} (only read while sprinting). Only the local
     * player fires {@link MoveYawEvent}.
     */
    @ModifyExpressionValue(method = "jumpFromGround", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getYRot()F"))
    private float cheat$jumpYaw(float yaw) {
        if (Client.isReady() && (Object) this instanceof LocalPlayer player && player == Minecraft.getInstance().player) {
            return Client.events().post(new MoveYawEvent(MoveYawEvent.Kind.JUMP, player, yaw)).getYaw();
        }
        return yaw;
    }
}
