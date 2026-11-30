package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Pose;

/**
 * Lets modules choose the player's pose: stand while sneaking, never crawl, keep standing in small gaps (NoPose).
 *
 * <p><b>When:</b> once per tick on the client thread, in {@code Player.updatePlayerPose()} (from
 * {@code Player.tick()}) for the local player, when vanilla sets the pose it chose: the desired pose (sleeping,
 * swimming, gliding, spin attack, crouching from the sneak key, or standing), or a smaller one when the desired pose
 * does not fit. Not fired when not even the swimming pose fits.</p>
 *
 * <p>The pose sets the hitbox and eye height on the client. The server computes the pose itself from the
 * sneak key it receives, so a different pose here is a client-side mismatch. Sneak slowdown and edge back-off
 * follow {@code isCrouching()}, not the pose; see {@link MoveKeysEvent}.</p>
 */
public final class PoseEvent extends Event {
    private final LocalPlayer player;
    private Pose pose;

    public PoseEvent(LocalPlayer player, Pose pose) {
        this.player = player;
        this.pose = pose;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    public Pose getPose() {
        return pose;
    }

    public void setPose(Pose pose) {
        this.pose = pose;
    }
}
