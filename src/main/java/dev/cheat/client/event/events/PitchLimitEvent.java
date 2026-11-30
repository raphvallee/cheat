package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;

/**
 * Lets modules remove or change the pitch limit of the mouse look (NoPitchLimit).
 *
 * <p><b>When:</b> on the client thread, in {@code Entity.turn()} for the local player, twice per mouse turn (for the
 * pitch and the previous-frame pitch), every frame the mouse moves. Vanilla clamps the pitch to -90 (up) and 90
 * (down) after adding the mouse movement.</p>
 *
 * <p>A pitch beyond 90 turns the view upside down on the client. Servers clamp or reject rotations outside -90 to
 * 90; send a clamped pitch with {@link MotionEvent} if needed.</p>
 */
public final class PitchLimitEvent extends Event {
    private final LocalPlayer player;
    private float min = -90.0F;
    private float max = 90.0F;

    public PitchLimitEvent(LocalPlayer player) {
        this.player = player;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    public float getMin() {
        return min;
    }

    public void setMin(float min) {
        this.min = min;
    }

    public float getMax() {
        return max;
    }

    public void setMax(float max) {
        this.max = max;
    }

    /**
     * Removes the limit.
     */
    public void unlimited() {
        min = -Float.MAX_VALUE;
        max = Float.MAX_VALUE;
    }
}
