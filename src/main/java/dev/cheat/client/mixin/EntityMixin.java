package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.MoveYawEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public abstract class EntityMixin {
    /**
     * The yaw {@code moveRelative} turns the movement input with. Only the local player's movement fires
     * {@link MoveYawEvent}; this also runs for every other entity, including server entities in singleplayer.
     */
    @ModifyExpressionValue(method = "moveRelative", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getYRot()F"))
    private float cheat$moveYaw(float yaw) {
        if (Client.isReady() && (Object) this instanceof LocalPlayer player && player == Minecraft.getInstance().player) {
            return Client.events().post(new MoveYawEvent(MoveYawEvent.Kind.MOVE, player, yaw)).getYaw();
        }
        return yaw;
    }
}
