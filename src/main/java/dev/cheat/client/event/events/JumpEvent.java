package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;
import net.minecraft.client.player.LocalPlayer;

/**
 * Fired when the player jumps off the ground (LongJump, HighJump, Spider, NoJumpDelay, jump-based Speed modes).
 *
 * <p><b>When:</b> on the client thread, in {@code LivingEntity.jumpFromGround()} for the local player. Vanilla calls
 * it from {@code aiStep()} when the jump key is held on the ground (see {@link JumpGroundEvent}), and when creative
 * flight starts on the ground. Modules may call {@code player.jumpFromGround()} directly.</p>
 * <ul>
 *     <li>{@link State#PRE}: before the jump changes the velocity. {@link #getPower()} is the upward velocity
 *     ({@code getJumpPower()}: the {@code jump_strength} attribute, honey and Jump Boost; 0.42 by default). Vanilla
 *     sets the vertical velocity to the larger of the power and the current vertical velocity, then adds the
 *     sprint boost ({@link MoveYawEvent} JUMP). Cancel to not jump; the 10 tick jump delay still starts.</li>
 *     <li>{@link State#POST}: after the jump changed the velocity. Not fired when PRE was cancelled or the power is
 *     0.</li>
 * </ul>
 *
 * <p>The delay between two jumps while holding the key is {@code noJumpDelay}, writable through
 * {@link dev.cheat.client.mixin.LivingEntityAccessor}.</p>
 */
public final class JumpEvent extends CancellableEvent {
    private final State state;
    private final LocalPlayer player;
    private float power;

    public JumpEvent(State state, LocalPlayer player, float power) {
        this.state = state;
        this.player = player;
        this.power = power;
    }

    public State getState() {
        return state;
    }

    public boolean isPre() {
        return state == State.PRE;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    /**
     * The upward velocity of the jump. Writable in {@link State#PRE}.
     */
    public float getPower() {
        return power;
    }

    public void setPower(float power) {
        this.power = power;
    }

    public enum State {PRE, POST}
}
