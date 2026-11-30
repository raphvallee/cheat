package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.MoveYawEvent;
import dev.cheat.client.event.events.PushEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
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

    // ---------------------------------------------------------------- pushing (PushEvent)

    @Unique
    private static boolean cheat$isLocalPlayer(Entity entity) {
        return Client.isReady() && entity instanceof LocalPlayer && entity == Minecraft.getInstance().player;
    }

    /**
     * Both pushes of a collision: on this entity ({@code this.push}) and on the other one ({@code entity.push}).
     * Only a push on the local player is cancellable.
     */
    @WrapOperation(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;push(DDD)V"))
    private void cheat$onEntityPush(Entity pushed, double x, double y, double z, Operation<Void> original) {
        if (cheat$isLocalPlayer(pushed) && Client.events().post(new PushEvent(PushEvent.Source.ENTITY)).isCancelled()) {
            return;
        }
        original.call(pushed, x, y, z);
    }

    @WrapOperation(method = "updateFluidInteraction", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/EntityFluidInteraction;applyCurrentTo(Lnet/minecraft/tags/TagKey;Lnet/minecraft/world/entity/Entity;D)V"))
    private void cheat$onFluidPush(EntityFluidInteraction interaction, TagKey<Fluid> fluid, Entity entity, double scale,
                                   Operation<Void> original) {
        if (cheat$isLocalPlayer(entity) && Client.events().post(new PushEvent(PushEvent.Source.FLUID)).isCancelled()) {
            return;
        }
        original.call(interaction, fluid, entity, scale);
    }
}
