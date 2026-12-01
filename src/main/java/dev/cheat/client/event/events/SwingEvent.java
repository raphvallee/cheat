package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;

/**
 * Fired when the player's arm swing animation starts (NoSwing, swing speed in Animations).
 *
 * <p><b>When:</b> on the client thread, in {@code LivingEntity.swing(hand, animation, ...)} for the local player,
 * right before the swing state starts the animation: after attacks, block hits and interactions
 * ({@code Minecraft.startAttack}, {@code continueAttack}, {@code startUseItem}), and from modules. It fires for every
 * call; vanilla then does not restart a swing that is still in its first half.</p>
 *
 * <p>Cancel to skip the animation on the client. In 26.3 the client swing sends no packet: the server learns of
 * attacks and block hits from {@code ServerboundPunchPacket} (cancel it with {@link PacketSendEvent} to hide the
 * swing from others). {@link #getDuration()} is the length in ticks (Haste and Mining Fatigue already applied; 6 for
 * most items).</p>
 */
public final class SwingEvent extends CancellableEvent {
    private final LocalPlayer player;
    private final InteractionHand hand;
    private int duration;

    public SwingEvent(LocalPlayer player, InteractionHand hand, int duration) {
        this.player = player;
        this.hand = hand;
        this.duration = duration;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    public InteractionHand getHand() {
        return hand;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }
}
