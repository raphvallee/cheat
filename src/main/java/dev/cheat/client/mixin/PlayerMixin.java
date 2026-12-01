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
import dev.cheat.client.event.events.AttackSlowdownEvent;
import dev.cheat.client.event.events.BlockPhysicsEvent;
import dev.cheat.client.event.events.BreakSpeedEvent;
import dev.cheat.client.event.events.EdgeBackOffEvent;
import dev.cheat.client.event.events.PoseEvent;
import dev.cheat.client.event.events.ReachEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class PlayerMixin {
    /**
     * The local player, or {@code null} for other players (also server players in singleplayer).
     */
    @Unique
    private LocalPlayer cheat$localPlayer() {
        return Client.isReady() && (Object) this instanceof LocalPlayer player
                && player == Minecraft.getInstance().player ? player : null;
    }

    @ModifyExpressionValue(method = "maybeBackOffFromEdge", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;isStayingOnGroundSurface()Z"))
    private boolean cheat$onEdgeBackOff(boolean sneaking) {
        LocalPlayer player = cheat$localPlayer();
        if (player == null) return sneaking;
        return Client.events().post(new EdgeBackOffEvent(player, sneaking)).isBackOff();
    }

    /*
     * Attack slowdown: the event is posted at the motion change and shared with the sprint stop right after it.
     */
    @WrapOperation(method = "causeExtraKnockback", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private void cheat$onAttackSlowdown(Player self, Vec3 motion, Operation<Void> original,
                                        @Local(argsOnly = true) Entity target,
                                        @Share("attackSlowdown") LocalRef<AttackSlowdownEvent> shared) {
        LocalPlayer player = cheat$localPlayer();
        if (player != null) shared.set(Client.events().post(new AttackSlowdownEvent(player, target)));
        if (shared.get() == null || shared.get().isSlowdown()) original.call(self, motion);
    }

    @WrapOperation(method = "causeExtraKnockback", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;setSprinting(Z)V"))
    private void cheat$onAttackStopSprint(Player self, boolean sprinting, Operation<Void> original,
                                          @Share("attackSlowdown") LocalRef<AttackSlowdownEvent> shared) {
        if (shared.get() == null || shared.get().isStopSprint()) original.call(self, sprinting);
    }

    // ---------------------------------------------------------------- pose (PoseEvent)

    @WrapOperation(method = "updatePlayerPose", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;setPose(Lnet/minecraft/world/entity/Pose;)V"))
    private void cheat$onPose(Player self, Pose pose, Operation<Void> original) {
        LocalPlayer player = cheat$localPlayer();
        original.call(self, player == null ? pose : Client.events().post(new PoseEvent(player, pose)).getPose());
    }

    // ---------------------------------------------------------------- block speed factor (BlockPhysicsEvent)

    @ModifyReturnValue(method = "getBlockSpeedFactor", at = @At("RETURN"))
    private float cheat$onSpeedFactor(float factor) {
        LocalPlayer player = cheat$localPlayer();
        if (player == null) return factor;
        return (float) Client.events().post(new BlockPhysicsEvent(BlockPhysicsEvent.Kind.SPEED_FACTOR, player,
                null, factor)).getValue();
    }

    // ---------------------------------------------------------------- break speed (BreakSpeedEvent)

    /*
     * For the local player the two penalties are skipped here and applied again by BreakSpeedEvent, so modules can
     * switch them off one by one.
     */
    @ModifyExpressionValue(method = "getDestroySpeed", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean cheat$breakWaterPenalty(boolean inWater, @Share("waterPenalty") LocalBooleanRef penalty) {
        if (cheat$localPlayer() == null) return inWater;
        penalty.set(inWater);
        return false;
    }

    @ModifyExpressionValue(method = "getDestroySpeed", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;onGround()Z"))
    private boolean cheat$breakAirPenalty(boolean onGround, @Share("airPenalty") LocalBooleanRef penalty) {
        if (cheat$localPlayer() == null) return onGround;
        penalty.set(!onGround);
        return true;
    }

    @ModifyReturnValue(method = "getDestroySpeed", at = @At("RETURN"))
    private float cheat$onBreakSpeed(float speed, @Local(argsOnly = true) BlockState state,
                                     @Share("waterPenalty") LocalBooleanRef waterPenalty,
                                     @Share("airPenalty") LocalBooleanRef airPenalty) {
        LocalPlayer player = cheat$localPlayer();
        if (player == null) return speed;
        float submergedFactor = (float) player.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED);
        return Client.events().post(new BreakSpeedEvent(player, state, speed, submergedFactor,
                waterPenalty.get(), airPenalty.get())).getSpeed();
    }

    // ---------------------------------------------------------------- reach (ReachEvent)

    @ModifyReturnValue(method = "entityInteractionRange", at = @At("RETURN"))
    private double cheat$onEntityReach(double range) {
        LocalPlayer player = cheat$localPlayer();
        return player == null ? range : Client.events().post(new ReachEvent(ReachEvent.Kind.ENTITY, player, range)).getRange();
    }

    @ModifyReturnValue(method = "blockInteractionRange", at = @At("RETURN"))
    private double cheat$onBlockReach(double range) {
        LocalPlayer player = cheat$localPlayer();
        return player == null ? range : Client.events().post(new ReachEvent(ReachEvent.Kind.BLOCK, player, range)).getRange();
    }
}
