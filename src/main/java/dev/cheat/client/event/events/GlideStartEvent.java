package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;

/**
 * Lets modules start elytra gliding without the jump key press (ElytraRecast, auto-glide when falling).
 *
 * <p><b>When:</b> once per tick on the client thread, in {@code LocalPlayer.aiStep()}, right after vanilla's own
 * glide start check (jump pressed this tick in the air, not on a ladder) and before the player travels.
 * {@link #isGliding()} tells whether the player glides now.</p>
 *
 * <p>{@link #setStart(boolean)} runs vanilla's start after the event: {@code tryToStartFallFlying()} (needs a usable
 * glider, not flying, not in a fluid, not already gliding) and, when it succeeds, the
 * {@code START_FALL_FLYING} command packet, exactly as a jump press would. The server checks the same conditions
 * (and that the player is not on ground).</p>
 */
public final class GlideStartEvent extends Event {
    private final LocalPlayer player;
    private boolean start;

    public GlideStartEvent(LocalPlayer player) {
        this.player = player;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    public boolean isGliding() {
        return player.isFallFlying();
    }

    public boolean isStart() {
        return start;
    }

    public void setStart(boolean start) {
        this.start = start;
    }
}
