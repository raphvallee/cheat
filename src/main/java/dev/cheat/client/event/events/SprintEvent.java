package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;

/**
 * Lets modules decide when the player starts or stops sprinting on land, in place of vanilla's checks.
 *
 * <p><b>When:</b> during {@code LocalPlayer.aiStep()}, after {@code input.tick()} read the keys and before
 * {@code LivingEntity.aiStep()} applies the input and moves the player. Fired from:</p>
 * <ul>
 *     <li>{@link Type#START}: {@code canStartSprinting()}, once per tick. {@link #getResult()} is whether sprinting
 *     may start. Vanilla then starts it when the sprint key is held (or forward was double-tapped).</li>
 *     <li>{@link Type#STOP}: {@code shouldStopRunSprinting()}, once per tick while sprinting and not swimming.
 *     {@link #getResult()} is whether sprinting must stop now.</li>
 * </ul>
 *
 * <p>Vanilla only lets the player sprint forward. {@link #resultWithDirection(boolean)} gives the result of the
 * same check with the direction condition replaced, keeping every other vanilla condition (food, item use,
 * sneaking, blindness, collisions, ...). For example, sprinting in any direction:</p>
 *
 * <pre>{@code
 * event.setResult(event.resultWithDirection(event.isMoving()));
 * }</pre>
 */
public final class SprintEvent extends Event {
    private final Type type;
    private final LocalPlayer player;
    private final boolean otherConditions;
    private boolean result;

    /**
     * @param otherConditions the vanilla check evaluated as if the player moved forward
     */
    public SprintEvent(Type type, LocalPlayer player, boolean otherConditions) {
        this.type = type;
        this.player = player;
        this.otherConditions = otherConditions;
        this.result = resultWithDirection(isMovingForward());
    }

    public Type getType() {
        return type;
    }

    public boolean isStart() {
        return type == Type.START;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    /**
     * {@link Type#START}: whether sprinting may start. {@link Type#STOP}: whether sprinting must stop.
     * Starts as vanilla's answer.
     */
    public boolean getResult() {
        return result;
    }

    public void setResult(boolean result) {
        this.result = result;
    }

    /**
     * What vanilla's check returns when the direction condition is {@code directionAllowed} instead of
     * "moving forward". All other vanilla conditions still apply.
     */
    public boolean resultWithDirection(boolean directionAllowed) {
        return type == Type.START ? otherConditions && directionAllowed : otherConditions || !directionAllowed;
    }

    /**
     * Vanilla's direction condition: the movement input points forward.
     */
    public boolean isMovingForward() {
        return player.input.hasForwardImpulse();
    }

    /**
     * Whether any movement key is held (the input vector is not zero).
     */
    public boolean isMoving() {
        return player.input.getMoveVector().lengthSquared() > 0;
    }

    public enum Type {START, STOP}
}
