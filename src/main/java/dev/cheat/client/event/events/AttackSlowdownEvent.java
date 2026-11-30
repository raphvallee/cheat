package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

/**
 * Lets modules keep the local player's speed and sprint after a knockback attack (KeepSprint).
 *
 * <p><b>When:</b> on the client thread, when the local player attacks with knockback (sprint hit or Knockback
 * enchantment), in {@code Player.causeExtraKnockback()} (from {@code Player.attack}). Vanilla then multiplies the
 * horizontal motion by 0.6 ({@link #isSlowdown()}) and stops sprinting ({@link #isStopSprint()}). Both start as
 * {@code true}.</p>
 *
 * <p>The server does the same on its side; with sprint kept, the next movement packet tells it the player is still
 * sprinting.</p>
 */
public final class AttackSlowdownEvent extends Event {
    private final LocalPlayer player;
    private final Entity target;
    private boolean slowdown = true;
    private boolean stopSprint = true;

    public AttackSlowdownEvent(LocalPlayer player, Entity target) {
        this.player = player;
        this.target = target;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    public Entity getTarget() {
        return target;
    }

    /**
     * Whether the horizontal motion is multiplied by 0.6.
     */
    public boolean isSlowdown() {
        return slowdown;
    }

    public void setSlowdown(boolean slowdown) {
        this.slowdown = slowdown;
    }

    /**
     * Whether sprinting stops.
     */
    public boolean isStopSprint() {
        return stopSprint;
    }

    public void setStopSprint(boolean stopSprint) {
        this.stopSprint = stopSprint;
    }
}
