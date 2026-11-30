package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Lets modules change the push of a Riptide trident (TridentBoost).
 *
 * <p><b>When:</b> on the client thread, when the local player releases a charged Riptide trident in water or rain,
 * in {@code TridentItem.releaseUsing()}, right before vanilla adds the push to the velocity
 * ({@code player.push}). {@link #getPush()} starts as the look direction times the Riptide strength (the enchantment's
 * {@code trident_spin_attack_strength}, 3 at level III), in blocks per tick. The spin attack and the lift of 1.2
 * blocks when on the ground follow.</p>
 *
 * <p>The server simulates the riptide itself; a much stronger push is corrected or flagged.</p>
 */
public final class RiptideEvent extends Event {
    private final LocalPlayer player;
    private Vec3 push;

    public RiptideEvent(LocalPlayer player, Vec3 push) {
        this.player = player;
        this.push = push;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    public Vec3 getPush() {
        return push;
    }

    public void setPush(Vec3 push) {
        this.push = push;
    }
}
