package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;

/**
 * Lets modules skip client ticks or run extra ones in a frame (TickBase, Blink-style lag, ticks shifting).
 *
 * <p><b>When:</b> once per frame on the client thread, in {@code Minecraft.runTick()}, right after the timer
 * computed how many ticks are due ({@code DeltaTracker.Timer.advanceGameTime}), before the queued packets and
 * tasks run and before the ticks. Not fired for frames that do not advance the game time (for example while a
 * frame is forced during loading).</p>
 *
 * <p>{@link #getTicks()} is usually 0 or 1. Set 0 to hold the game back (the time is not saved: the skipped ticks
 * are lost unless added later), or more to catch up quickly. Vanilla runs at most 10 per frame. Each tick is a full
 * {@code Minecraft.tick()} with {@link TickEvent}, player movement and packets. The partial tick used for
 * rendering does not change. {@link TimerEvent} changes the tick length instead.</p>
 */
public final class ClientTicksEvent extends Event {
    private int ticks;

    public ClientTicksEvent(int ticks) {
        this.ticks = ticks;
    }

    public int getTicks() {
        return ticks;
    }

    public void setTicks(int ticks) {
        this.ticks = ticks;
    }
}
