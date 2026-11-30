package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;

/**
 * Lets modules give the player's movement a different yaw than the player's real rotation, without changing the
 * rotation (MoveFix: move along a silent rotation sent in {@link MotionEvent}). The camera, the rotation sent to the
 * server and every other use of the yaw are unchanged.
 *
 * <p><b>When:</b> during {@code LivingEntity.aiStep()}, each time vanilla reads the local player's yaw to move:</p>
 * <ul>
 *     <li>{@link Kind#JUMP}: in {@code jumpFromGround()}, for the sprint-jump boost (only when sprinting). Fired
 *     before {@link Kind#MOVE} in the same tick.</li>
 *     <li>{@link Kind#MOVE}: in {@code Entity.moveRelative()}, which turns the movement input into motion. Usually
 *     once per tick (walking, swimming, flying, lava), not while gliding with an elytra.</li>
 * </ul>
 */
public final class MoveYawEvent extends Event {
    private final Kind kind;
    private final LocalPlayer player;
    private float yaw;

    public MoveYawEvent(Kind kind, LocalPlayer player, float yaw) {
        this.kind = kind;
        this.player = player;
        this.yaw = yaw;
    }

    public Kind getKind() {
        return kind;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    /**
     * The yaw used for this movement, in degrees. Starts as the player's real yaw.
     */
    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public enum Kind {JUMP, MOVE}
}
