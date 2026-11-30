package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Fired around every melee attack of the player on an entity (Criticals, AutoWeapon, SuperKnockback, MaceKill,
 * Backtrack, TargetLock).
 *
 * <p><b>When:</b> on the client thread, in {@code MultiPlayerGameMode.attack()}: when the attack key hits an entity
 * ({@code Minecraft.startAttack}), and whenever a module calls {@code mc.gameMode.attack(...)}.</p>
 * <ul>
 *     <li>{@link State#PRE}: at the start, before the selected hotbar slot is synced and before
 *     {@code ServerboundAttackPacket} is sent. Switch items or send packets (criticals) here. Cancel to skip the
 *     packet, the client-side attack ({@code Player.attack}: knockback, sprint stop, sweep) and the attack strength
 *     reset. {@code Minecraft.startAttack} still swings the arm and sends {@code ServerboundPunchPacket}.</li>
 *     <li>{@link State#POST}: after the packet was sent, the client-side attack ran and the attack strength ticker
 *     was reset. Not fired when PRE was cancelled.</li>
 * </ul>
 *
 * <p>Spears and other piercing weapons do not use this path ({@code MultiPlayerGameMode.piercingAttack}).</p>
 */
public final class AttackEvent extends CancellableEvent {
    private final State state;
    private final Player player;
    private final Entity target;

    public AttackEvent(State state, Player player, Entity target) {
        this.state = state;
        this.player = player;
        this.target = target;
    }

    public State getState() {
        return state;
    }

    public boolean isPre() {
        return state == State.PRE;
    }

    public Player getPlayer() {
        return player;
    }

    public Entity getTarget() {
        return target;
    }

    public enum State {PRE, POST}
}
