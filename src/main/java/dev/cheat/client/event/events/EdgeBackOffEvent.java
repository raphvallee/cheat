package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;

/**
 * Decides whether the local player is kept from walking off block edges, like when sneaking (SafeWalk, Eagle).
 *
 * <p><b>When:</b> every time the player moves itself, in {@code Player.maybeBackOffFromEdge()} (from
 * {@code Entity.move}), where vanilla asks {@code isStayingOnGroundSurface()}. {@link #isBackOff()} starts as
 * vanilla's answer: whether the sneak key is held. Vanilla still only backs off when not flying, not moving up and
 * standing on (or just above) ground.</p>
 *
 * <p>Only the edge check changes: the player does not sneak, so it keeps its walking speed and the server does not
 * see a sneak.</p>
 */
public final class EdgeBackOffEvent extends Event {
    private final LocalPlayer player;
    private boolean backOff;

    public EdgeBackOffEvent(LocalPlayer player, boolean backOff) {
        this.player = player;
        this.backOff = backOff;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    public boolean isBackOff() {
        return backOff;
    }

    public void setBackOff(boolean backOff) {
        this.backOff = backOff;
    }
}
