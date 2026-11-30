package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;

/**
 * Lets modules speed up or slow down the whole game on the client (Timer).
 *
 * <p><b>When:</b> once per frame on the client thread, when {@code DeltaTracker.Timer.advanceGameTime()} asks
 * {@code Minecraft.getTickTargetMillis()} how long a tick lasts (50 ms, more when the server's tick rate is
 * lowered with {@code /tick rate}). The length is divided by {@link #getSpeed()}.</p>
 *
 * <p>A speed of 2 runs 40 client ticks per second: the player moves, attacks and sends movement packets twice as
 * often; entities, the world time and animations also run faster on the client. Vanilla still runs at most 10
 * ticks per frame. Servers notice more movement packets than ticks; balance timer modes with slower periods. To skip
 * or add single ticks, use {@link ClientTicksEvent}.</p>
 */
public final class TimerEvent extends Event {
    private float speed = 1.0F;

    /**
     * The game speed multiplier, 1 is normal. Values of 0 or less are ignored.
     */
    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }
}
