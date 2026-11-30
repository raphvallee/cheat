package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.BlockPickEvent;
import dev.cheat.client.event.events.GlideStartEvent;
import dev.cheat.client.event.events.MotionEvent;
import dev.cheat.client.event.events.MoveInputEvent;
import dev.cheat.client.event.events.MoveKeysEvent;
import dev.cheat.client.event.events.HitboxEvent;
import dev.cheat.client.event.events.PlayerTickEvent;
import dev.cheat.client.event.events.PortalScreenEvent;
import dev.cheat.client.event.events.PushEvent;
import dev.cheat.client.event.events.SprintEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    // Values replaced during MotionEvent PRE, restored after the movement packet was sent.
    @Unique
    private boolean cheat$motionActive;
    @Unique
    private boolean cheat$motionSpoofed;
    @Unique
    private float cheat$realYaw;
    @Unique
    private float cheat$realPitch;
    @Unique
    private boolean cheat$realOnGround;

    @Shadow
    protected abstract boolean isControlledCamera();

    @Unique
    private LocalPlayer cheat$self() {
        return (LocalPlayer) (Object) this;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void cheat$onPlayerTick(CallbackInfo ci) {
        if (Client.isReady()) Client.events().post(new PlayerTickEvent(cheat$self()));
    }

    /**
     * Right before the movement (or riding rotation) packet is built. The spoofed rotation and ground state are
     * written into the player so vanilla sends them, then restored in {@link #cheat$onMotionPost}: the camera never
     * sees them (silent rotations).
     */
    @Inject(method = "sendChanges", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isPassenger()Z", ordinal = 0))
    private void cheat$onMotionPre(CallbackInfo ci) {
        if (!Client.isReady()) return;
        LocalPlayer player = cheat$self();
        cheat$motionActive = true;
        cheat$realYaw = player.getYRot();
        cheat$realPitch = player.getXRot();
        cheat$realOnGround = player.onGround();
        MotionEvent event = Client.events().post(new MotionEvent(MotionEvent.State.PRE,
                player.getX(), player.getY(), player.getZ(), cheat$realYaw, cheat$realPitch, cheat$realOnGround));
        cheat$motionSpoofed = event.getYaw() != cheat$realYaw || event.getPitch() != cheat$realPitch
                || event.isOnGround() != cheat$realOnGround;
        if (cheat$motionSpoofed) {
            player.setYRot(event.getYaw());
            player.setXRot(event.getPitch());
            player.setOnGround(event.isOnGround());
        }
    }

    @Inject(method = "sendChanges", at = @At("RETURN"))
    private void cheat$onMotionPost(CallbackInfo ci) {
        if (!Client.isReady() || !cheat$motionActive) return;
        LocalPlayer player = cheat$self();
        cheat$motionActive = false;
        if (cheat$motionSpoofed) {
            player.setYRot(cheat$realYaw);
            player.setXRot(cheat$realPitch);
            player.setOnGround(cheat$realOnGround);
            cheat$motionSpoofed = false;
        }
        Client.events().post(new MotionEvent(MotionEvent.State.POST,
                player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot(), player.onGround()));
    }

    // ---------------------------------------------------------------- sprint (SprintEvent)

    /*
     * The sprint checks are evaluated as if the player moved forward. The direction condition is put back in
     * SprintEvent, so modules can replace it while every other vanilla condition still applies.
     */
    @ModifyExpressionValue(method = "canStartSprinting", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/ClientInput;hasForwardImpulse()Z"))
    private boolean cheat$startIgnoringDirection(boolean forward) {
        return true;
    }

    @ModifyExpressionValue(method = "shouldStopRunSprinting", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/ClientInput;hasForwardImpulse()Z"))
    private boolean cheat$stopIgnoringDirection(boolean forward) {
        return true;
    }

    @ModifyReturnValue(method = "canStartSprinting", at = @At("RETURN"))
    private boolean cheat$onSprintStart(boolean otherConditions) {
        return cheat$sprint(SprintEvent.Type.START, otherConditions);
    }

    @ModifyReturnValue(method = "shouldStopRunSprinting", at = @At("RETURN"))
    private boolean cheat$onSprintStop(boolean otherConditions) {
        return cheat$sprint(SprintEvent.Type.STOP, otherConditions);
    }

    @Unique
    private boolean cheat$sprint(SprintEvent.Type type, boolean otherConditions) {
        // The event starts with vanilla's answer, so the result is unchanged while the client is not ready.
        SprintEvent event = new SprintEvent(type, cheat$self(), otherConditions);
        if (Client.isReady()) Client.events().post(event);
        return event.getResult();
    }

    // ---------------------------------------------------------------- movement keys (MoveKeysEvent)

    @Inject(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/ClientInput;tick()V", shift = At.Shift.AFTER))
    private void cheat$onMoveKeys(CallbackInfo ci) {
        if (!Client.isReady()) return;
        ClientInput input = cheat$self().input;
        MoveKeysEvent event = Client.events().post(new MoveKeysEvent(cheat$self(), input.keyPresses, input.getMoveVector()));
        input.keyPresses = event.getInput();
        ((ClientInputAccessor) input).setMoveVector(event.getMoveVector());
    }

    // ---------------------------------------------------------------- elytra start (GlideStartEvent)

    /**
     * Right after vanilla's jump-to-glide check, where {@code wasFallFlying} is stored.
     */
    @Inject(method = "aiStep", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/player/LocalPlayer;wasFallFlying:Z", opcode = 181 /* PUTFIELD */))
    private void cheat$onGlideStart(CallbackInfo ci) {
        if (!Client.isReady()) return;
        LocalPlayer player = cheat$self();
        if (Client.events().post(new GlideStartEvent(player)).isStart() && player.tryToStartFallFlying()) {
            player.connection.send(new ServerboundPlayerCommandPacket(player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
        }
    }

    // ---------------------------------------------------------------- movement input (MoveInputEvent)

    @Inject(method = "applyInput", at = @At("RETURN"))
    private void cheat$onMoveInput(CallbackInfo ci) {
        if (!Client.isReady() || !isControlledCamera()) return;
        LocalPlayer player = cheat$self();
        MoveInputEvent event = Client.events().post(new MoveInputEvent(player, player.input.getMoveVector(),
                player.isUsingItem() && !player.isPassenger(), player.isMovingSlowly(),
                player.xxa, player.zza, player.input.keyPresses.jump()));
        player.xxa = event.getStrafe();
        player.zza = event.getForward();
        player.setJumping(event.isJumping());
    }

    // ---------------------------------------------------------------- block push-out (PushEvent)

    @Inject(method = "moveTowardsClosestSpace", at = @At("HEAD"), cancellable = true)
    private void cheat$onBlockPush(double x, double z, CallbackInfo ci) {
        if (Client.isReady() && Client.events().post(new PushEvent(PushEvent.Source.BLOCK)).isCancelled()) ci.cancel();
    }

    // ---------------------------------------------------------------- targeting (HitboxEvent)

    /**
     * The area searched for entities around the view ray; grown so that bigger {@link HitboxEvent} margins are found.
     */
    @WrapOperation(method = "pick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/phys/AABB;inflate(DDD)Lnet/minecraft/world/phys/AABB;"))
    private static AABB cheat$growPickSearch(AABB box, double x, double y, double z, Operation<AABB> original) {
        double extra = Client.hasListeners(HitboxEvent.class) ? HitboxEvent.MAX_SEARCH_MARGIN - 1.0 : 0.0;
        return original.call(box, x + extra, y + extra, z + extra);
    }

    // ---------------------------------------------------------------- crosshair block (BlockPickEvent)

    @WrapOperation(method = "pick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;pick(DFZ)Lnet/minecraft/world/phys/HitResult;"))
    private static HitResult cheat$onBlockPick(Entity cameraEntity, double range, float partialTicks, boolean fluids,
                                               Operation<HitResult> original) {
        if (!Client.isReady()) return original.call(cameraEntity, range, partialTicks, fluids);
        BlockPickEvent event = Client.events().post(new BlockPickEvent(cameraEntity, range, partialTicks, fluids));
        if (event.getResult() != null) return event.getResult();
        return original.call(cameraEntity, range, partialTicks, event.isIncludeFluids());
    }

    // ---------------------------------------------------------------- portals (PortalScreenEvent)

    @ModifyExpressionValue(method = "handlePortalTransitionEffect", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/Screen;isAllowedInPortal()Z"))
    private boolean cheat$onPortalScreen(boolean allowed) {
        if (!Client.isReady()) return allowed;
        return Client.events().post(new PortalScreenEvent(Minecraft.getInstance().gui.screen(), allowed)).isAllowed();
    }
}
