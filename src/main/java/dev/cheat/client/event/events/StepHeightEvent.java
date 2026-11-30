package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;

/**
 * Lets modules change how high the player steps up without jumping (Step).
 *
 * <p><b>When:</b> on the client thread, every call of {@code LivingEntity.maxUpStep()} for the local player.
 * Vanilla reads it in {@code Entity.collide()} during each {@code move()} (stepping up blocks), in the edge back-off
 * of sneaking ({@code Player.maybeBackOffFromEdge}) and for auto-jump. {@link #getHeight()} starts as the
 * {@code step_height} attribute (0.6), at least 1 while controlling a mount.</p>
 *
 * <p>A successful step fires {@link StepEvent}. The server accepts steps up to its own step height; higher steps
 * need extra packets.</p>
 */
public final class StepHeightEvent extends Event {
    private final LocalPlayer player;
    private float height;

    public StepHeightEvent(LocalPlayer player, float height) {
        this.player = player;
        this.height = height;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    public float getHeight() {
        return height;
    }

    public void setHeight(float height) {
        this.height = height;
    }
}
