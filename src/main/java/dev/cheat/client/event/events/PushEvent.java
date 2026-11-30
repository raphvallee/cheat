package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;

/**
 * Fired before the local player is pushed. Cancel it to not be pushed (NoPush).
 *
 * <p><b>When:</b> on the client thread, during the player's tick:</p>
 * <ul>
 *     <li>{@link Source#ENTITY}: another entity collides with the player, in {@code Entity.push(Entity)} (both when
 *     the player pushes the other entity and when it is pushed by it). Only the push on the player is
 *     cancelled.</li>
 *     <li>{@link Source#FLUID}: flowing water or lava carries the player, in {@code Entity.updateFluidInteraction()}
 *     ({@code EntityFluidInteraction.applyCurrentTo}). Fired once per fluid type and tick.</li>
 *     <li>{@link Source#BLOCK}: the player is pushed out of a block it is stuck in, in
 *     {@code LocalPlayer.moveTowardsClosestSpace()}. Fired 4 times per tick (once per corner).</li>
 * </ul>
 * <p>Knockback from attacks and explosions comes from the server as a motion packet: use
 * {@link PacketReceiveEvent} for those.</p>
 */
public final class PushEvent extends CancellableEvent {
    private final Source source;

    public PushEvent(Source source) {
        this.source = source;
    }

    public Source getSource() {
        return source;
    }

    public enum Source {ENTITY, FLUID, BLOCK}
}
