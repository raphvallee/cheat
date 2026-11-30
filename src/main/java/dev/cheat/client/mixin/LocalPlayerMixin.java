package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.MotionEvent;
import dev.cheat.client.event.events.PlayerTickEvent;
import dev.cheat.client.event.events.PreTravelEvent;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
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

    @Inject(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/AbstractClientPlayer;aiStep()V"))
    private void cheat$onPreTravel(CallbackInfo ci) {
        if (Client.isReady()) Client.events().post(new PreTravelEvent(cheat$self()));
    }
}
