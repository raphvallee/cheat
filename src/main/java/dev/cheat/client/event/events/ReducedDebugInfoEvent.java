package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;

/**
 * Lets modules show the full F3 debug screen when the server or the options reduce it (AntiReducedDebugInfo).
 *
 * <p><b>When:</b> on the client thread, every call of {@code Minecraft.showOnlyReducedInfo()}: the F3 screen entries
 * (coordinates, facing, chunk and light information, ...) and the hitbox / chunk border debug keys check it.
 * {@link #isReduced()} starts as vanilla's value: the server's {@code reducedDebugInfo} game rule or the
 * "Reduced Debug Info" option.</p>
 */
public final class ReducedDebugInfoEvent extends Event {
    private boolean reduced;

    public ReducedDebugInfoEvent(boolean reduced) {
        this.reduced = reduced;
    }

    public boolean isReduced() {
        return reduced;
    }

    public void setReduced(boolean reduced) {
        this.reduced = reduced;
    }
}
