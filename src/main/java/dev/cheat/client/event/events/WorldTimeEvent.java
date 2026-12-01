package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;

/**
 * Lets modules show another time of day on the client (CustomAmbience, Time changer).
 *
 * <p><b>When:</b> on the client thread, every read of a world clock's {@code totalTicks()} on the client
 * ({@code ClientClockManager.ClientClockInstance}). The day cycle in 26.3 runs on these clocks: the sun, moon and
 * star angles, the sky and light colors are computed from them through the dimension's timelines. Several times per
 * frame. Only built while a handler is subscribed.</p>
 *
 * <p>{@link #getTime()} is the clock's tick count (0 is sunrise in the overworld, 6000 noon, 13000 night, one day is
 * 24000). The server keeps the real time and keeps sending it; the change is visual. The game time
 * ({@code level.getGameTime()}) is separate and not affected. The fractional part of the clock is not changed.</p>
 */
public final class WorldTimeEvent extends Event {
    private long time;

    public WorldTimeEvent(long time) {
        this.time = time;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }
}
