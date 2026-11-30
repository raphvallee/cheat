package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;

/**
 * Lets modules change how far the player reaches entities and blocks (Reach; also seen by modules that use the
 * vanilla range checks).
 *
 * <p><b>When:</b> on the client thread, every call of {@code Player.entityInteractionRange()} ({@link Kind#ENTITY})
 * or {@code Player.blockInteractionRange()} ({@link Kind#BLOCK}) on the local player. Vanilla reads them when it
 * picks the crosshair target ({@code LocalPlayer.raycastHitResult}, every frame and tick), in
 * {@code isWithinEntityInteractionRange} / {@code isWithinBlockInteractionRange} and for open containers.
 * {@link #getRange()} starts as the attribute value (3 and 4.5 in survival).</p>
 *
 * <p>The server checks the range itself with a small margin. Weapons with an {@code attack_range} component
 * (spears) pick their target with their own range.</p>
 */
public final class ReachEvent extends Event {
    private final Kind kind;
    private final LocalPlayer player;
    private double range;

    public ReachEvent(Kind kind, LocalPlayer player, double range) {
        this.kind = kind;
        this.player = player;
        this.range = range;
    }

    public Kind getKind() {
        return kind;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    public double getRange() {
        return range;
    }

    public void setRange(double range) {
        this.range = range;
    }

    public enum Kind {ENTITY, BLOCK}
}
