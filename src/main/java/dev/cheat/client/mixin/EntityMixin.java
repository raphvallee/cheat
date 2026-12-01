package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.BlockPhysicsEvent;
import dev.cheat.client.event.events.EntityInterpolationEvent;
import dev.cheat.client.event.events.MoveYawEvent;
import dev.cheat.client.event.events.PitchLimitEvent;
import dev.cheat.client.event.events.PlayerMoveEvent;
import dev.cheat.client.event.events.PushEvent;
import dev.cheat.client.event.events.StepEvent;
import dev.cheat.client.event.events.StuckInBlockEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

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

    // ---------------------------------------------------------------- movement (PlayerMoveEvent, StepEvent)

    @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true)
    private Vec3 cheat$onPlayerMove(Vec3 movement, @Local(argsOnly = true) MoverType type) {
        if (!cheat$isLocalPlayer((Entity) (Object) this)) return movement;
        return Client.events().post(new PlayerMoveEvent((LocalPlayer) (Object) this, type, movement)).getMovement();
    }

    /**
     * The step-up result of {@code collide}, returned only when stepping gets further than not stepping.
     */
    @ModifyExpressionValue(method = "collide", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/phys/Vec3;subtract(DDD)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 cheat$onStep(Vec3 stepped, @Local(argsOnly = true) Vec3 requested) {
        if (!cheat$isLocalPlayer((Entity) (Object) this)) return stepped;
        return Client.events().post(new StepEvent((LocalPlayer) (Object) this, requested, stepped)).getMovement();
    }

    // ---------------------------------------------------------------- pitch limit (PitchLimitEvent)

    /**
     * Both pitch clamps of {@code turn}: the pitch and the previous pitch.
     */
    @WrapOperation(method = "turn", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F"))
    private float cheat$onPitchLimit(float value, float min, float max, Operation<Float> original) {
        if (!cheat$isLocalPlayer((Entity) (Object) this)) return original.call(value, min, max);
        PitchLimitEvent event = Client.events().post(new PitchLimitEvent((LocalPlayer) (Object) this));
        return original.call(value, event.getMin(), event.getMax());
    }

    // ---------------------------------------------------------------- interpolation (EntityInterpolationEvent)

    /**
     * Returning {@code false} makes vanilla set the position and rotation directly.
     */
    @WrapOperation(method = "moveOrInterpolateTo(Lnet/minecraft/world/entity/PositionPath;FFZ)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/InterpolationHandler;interpolateTo(Lnet/minecraft/world/entity/PositionPath;FFZ)Z"))
    private boolean cheat$onInterpolate(InterpolationHandler handler, PositionPath position, float yRot, float xRot,
                                        boolean hasRotation, Operation<Boolean> original) {
        Entity self = (Entity) (Object) this;
        if (Client.hasListeners(EntityInterpolationEvent.class) && self.level().isClientSide()
                && Client.events().post(new EntityInterpolationEvent(self)).isCancelled()) {
            handler.cancel();
            return false;
        }
        return original.call(handler, position, yRot, xRot, hasRotation);
    }

    // ---------------------------------------------------------------- block physics (BlockPhysicsEvent, StuckInBlockEvent)

    @ModifyReturnValue(method = "getBlockJumpFactor", at = @At("RETURN"))
    private float cheat$onJumpFactor(float factor) {
        if (!cheat$isLocalPlayer((Entity) (Object) this)) return factor;
        return (float) Client.events().post(new BlockPhysicsEvent(BlockPhysicsEvent.Kind.JUMP_FACTOR,
                (LocalPlayer) (Object) this, null, factor)).getValue();
    }

    @WrapOperation(method = "restituteMovementAfterCollisions", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getBlockBounciness(Lnet/minecraft/world/level/block/Block;)D"))
    private double cheat$onBounce(Entity self, Block block, Operation<Double> original,
                                  @Local(argsOnly = true) BlockState state) {
        double bounce = original.call(self, block);
        if (!cheat$isLocalPlayer(self)) return bounce;
        return Client.events().post(new BlockPhysicsEvent(BlockPhysicsEvent.Kind.BOUNCE,
                (LocalPlayer) self, state, bounce)).getValue();
    }

    /**
     * Also reached through {@code Player.makeStuckInBlock}, which calls this unless the player is flying.
     */
    @WrapMethod(method = "makeStuckInBlock")
    private void cheat$onStuckInBlock(BlockState state, Vec3 multiplier, Operation<Void> original) {
        if (!cheat$isLocalPlayer((Entity) (Object) this)) {
            original.call(state, multiplier);
            return;
        }
        StuckInBlockEvent event = Client.events().post(new StuckInBlockEvent((LocalPlayer) (Object) this, state, multiplier));
        if (!event.isCancelled()) original.call(state, event.getMultiplier());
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
