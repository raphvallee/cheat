package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.BlockPhysicsEvent;
import dev.cheat.client.event.events.EffectEvent;
import dev.cheat.client.event.events.ElytraRotationEvent;
import dev.cheat.client.event.events.FluidTravelEvent;
import dev.cheat.client.event.events.JumpEvent;
import dev.cheat.client.event.events.JumpGroundEvent;
import dev.cheat.client.event.events.MoveYawEvent;
import dev.cheat.client.event.events.StepHeightEvent;
import dev.cheat.client.event.events.SwingEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Movement physics of living entities. Every method here also runs for other entities, and on the integrated server
 * thread in singleplayer: only the local player fires events.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    /**
     * This entity if it is the local player, otherwise {@code null}.
     */
    @Unique
    private LocalPlayer cheat$localPlayer() {
        return Client.isReady() && (Object) this instanceof LocalPlayer player
                && player == Minecraft.getInstance().player ? player : null;
    }

    /**
     * The yaw of the sprint-jump boost in {@code jumpFromGround} (only read while sprinting). Only the local
     * player fires {@link MoveYawEvent}.
     */
    @ModifyExpressionValue(method = "jumpFromGround", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getYRot()F"))
    private float cheat$jumpYaw(float yaw) {
        LocalPlayer player = cheat$localPlayer();
        return player == null ? yaw : Client.events().post(new MoveYawEvent(MoveYawEvent.Kind.JUMP, player, yaw)).getYaw();
    }

    // ---------------------------------------------------------------- jumping (JumpEvent, JumpGroundEvent)

    /**
     * Vanilla skips the jump when the power is 1e-5 or less, so a cancelled jump returns 0.
     */
    @ModifyExpressionValue(method = "jumpFromGround", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getJumpPower()F"))
    private float cheat$onJump(float power, @Share("jumped") LocalBooleanRef jumped) {
        LocalPlayer player = cheat$localPlayer();
        if (player == null) return power;
        JumpEvent event = Client.events().post(new JumpEvent(JumpEvent.State.PRE, player, power));
        float result = event.isCancelled() ? 0.0F : event.getPower();
        jumped.set(result > 1.0E-5F);
        return result;
    }

    @Inject(method = "jumpFromGround", at = @At("RETURN"))
    private void cheat$afterJump(CallbackInfo ci, @Share("jumped") LocalBooleanRef jumped) {
        LocalPlayer player = cheat$localPlayer();
        if (player != null && jumped.get()) {
            Client.events().post(new JumpEvent(JumpEvent.State.POST, player, (float) player.getDeltaMovement().y));
        }
    }

    /**
     * The third {@code onGround()} of {@code aiStep} is the ground part of the jump check
     * {@code (onGround() || in shallow water) && noJumpDelay == 0}; the first two belong to the water and lava
     * branches.
     */
    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;onGround()Z", ordinal = 2))
    private boolean cheat$onJumpGround(boolean onGround) {
        LocalPlayer player = cheat$localPlayer();
        return player == null ? onGround : Client.events().post(new JumpGroundEvent(player, onGround)).isOnGround();
    }

    // ---------------------------------------------------------------- block physics (BlockPhysicsEvent, FluidTravelEvent)

    @WrapOperation(method = "travelInAir", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;getFriction()F"))
    private float cheat$onFriction(Block block, Operation<Float> original, @Local BlockPos below) {
        float friction = original.call(block);
        LocalPlayer player = cheat$localPlayer();
        if (player == null) return friction;
        return (float) Client.events().post(new BlockPhysicsEvent(BlockPhysicsEvent.Kind.FRICTION, player,
                player.level().getBlockState(below), friction)).getValue();
    }

    @WrapOperation(method = "travel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;shouldTravelInFluid(Lnet/minecraft/world/level/material/FluidState;)Z"))
    private boolean cheat$onFluidTravel(LivingEntity self, FluidState fluid, Operation<Boolean> original) {
        boolean inFluid = original.call(self, fluid);
        LocalPlayer player = cheat$localPlayer();
        if (player == null) return inFluid;
        return Client.events().post(new FluidTravelEvent(player, fluid, inFluid)).isFluidTravel();
    }

    // ---------------------------------------------------------------- arm swing (SwingEvent)

    @WrapOperation(method = "swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity$SwingState;startIfAble(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;I)Z"))
    private boolean cheat$onSwing(LivingEntity.SwingState swingState, InteractionHand hand, SwingAnimation animation,
                                  int duration, Operation<Boolean> original) {
        LocalPlayer player = cheat$localPlayer();
        if (player == null) return original.call(swingState, hand, animation, duration);
        SwingEvent event = Client.events().post(new SwingEvent(player, hand, duration));
        return !event.isCancelled() && original.call(swingState, hand, animation, event.getDuration());
    }

    // ---------------------------------------------------------------- effects (EffectEvent)

    @ModifyReturnValue(method = "hasEffect", at = @At("RETURN"))
    private boolean cheat$onHasEffect(boolean has, @Local(argsOnly = true) Holder<MobEffect> effect) {
        if (!Client.hasListeners(EffectEvent.class)) return has;
        LocalPlayer player = cheat$localPlayer();
        if (player == null) return has;
        return Client.events().post(new EffectEvent(player, effect, player.getActiveEffectsMap().get(effect)))
                .getInstance() != null;
    }

    @ModifyReturnValue(method = "getEffect", at = @At("RETURN"))
    private MobEffectInstance cheat$onGetEffect(MobEffectInstance instance, @Local(argsOnly = true) Holder<MobEffect> effect) {
        if (!Client.hasListeners(EffectEvent.class)) return instance;
        LocalPlayer player = cheat$localPlayer();
        if (player == null) return instance;
        return Client.events().post(new EffectEvent(player, effect, instance)).getInstance();
    }

    // ---------------------------------------------------------------- elytra (ElytraRotationEvent)

    @WrapOperation(method = "updateFallFlyingMovement", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getLookAngle()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 cheat$onElytraLook(LivingEntity self, Operation<Vec3> original,
                                    @Share("elytra") LocalRef<ElytraRotationEvent> shared) {
        LocalPlayer player = cheat$localPlayer();
        if (player == null) return original.call(self);
        ElytraRotationEvent event = Client.events().post(new ElytraRotationEvent(player, player.getYRot(), player.getXRot()));
        shared.set(event);
        return Entity.calculateViewVector(event.getPitch(), event.getYaw());
    }

    @WrapOperation(method = "updateFallFlyingMovement", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getXRot()F"))
    private float cheat$onElytraPitch(LivingEntity self, Operation<Float> original,
                                      @Share("elytra") LocalRef<ElytraRotationEvent> shared) {
        return shared.get() != null ? shared.get().getPitch() : original.call(self);
    }

    // ---------------------------------------------------------------- stepping (StepHeightEvent)

    @ModifyReturnValue(method = "maxUpStep", at = @At("RETURN"))
    private float cheat$onStepHeight(float height) {
        LocalPlayer player = cheat$localPlayer();
        return player == null ? height : Client.events().post(new StepHeightEvent(player, height)).getHeight();
    }
}
