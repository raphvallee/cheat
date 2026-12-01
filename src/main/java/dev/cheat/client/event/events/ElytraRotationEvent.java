package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;

/**
 * Lets modules steer elytra flight with another rotation than the camera (ElytraTarget, silent elytra aim).
 *
 * <p><b>When:</b> once per tick on the client thread while gliding, in {@code LivingEntity.updateFallFlyingMovement()}
 * (from {@code travel()}) for the local player. Vanilla turns the velocity toward the look direction and gains or
 * loses height from the pitch; the rotation set here is used instead, while the camera and the rotation sent to the
 * server stay unchanged (send a matching rotation with {@link MotionEvent} if the server should agree).</p>
 */
public final class ElytraRotationEvent extends Event {
    private final LocalPlayer player;
    private float yaw;
    private float pitch;

    public ElytraRotationEvent(LocalPlayer player, float yaw, float pitch) {
        this.player = player;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    /**
     * Pitch in degrees, positive is down.
     */
    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }
}
