package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lets modules change the player's block breaking speed, including vanilla's underwater and airborne penalties
 * (AutoTool, NoSlowBreak, FastBreak).
 *
 * <p><b>When:</b> on the client thread, at the end of {@code Player.getDestroySpeed()} for the local player.
 * Vanilla calls it through {@code BlockState.getDestroyProgress()}: every tick while breaking, and once when
 * breaking starts (the instant-break check). Modules that call it get the changed value too.</p>
 *
 * <p>{@link #getBaseSpeed()} is the speed with the held tool, the {@code mining_efficiency} attribute, Haste,
 * Mining Fatigue and the {@code block_break_speed} attribute, before the penalties. {@link #getSpeed()} starts as
 * vanilla's result and follows the penalty switches, unless set directly with {@link #setSpeed(float)}.</p>
 *
 * <p>The server computes its own speed and rejects breaks that finish much too early.</p>
 */
public final class BreakSpeedEvent extends Event {
    private final LocalPlayer player;
    private final BlockState state;
    private final float baseSpeed;
    private final float submergedFactor;
    private boolean waterPenalty;
    private boolean airPenalty;
    private float speed;
    private boolean speedSet;

    public BreakSpeedEvent(LocalPlayer player, BlockState state, float baseSpeed, float submergedFactor,
                           boolean waterPenalty, boolean airPenalty) {
        this.player = player;
        this.state = state;
        this.baseSpeed = baseSpeed;
        this.submergedFactor = submergedFactor;
        this.waterPenalty = waterPenalty;
        this.airPenalty = airPenalty;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    public BlockState getState() {
        return state;
    }

    public float getBaseSpeed() {
        return baseSpeed;
    }

    /**
     * Whether the underwater penalty applies: eyes in water, speed times the {@code submerged_mining_speed}
     * attribute (0.2 by default).
     */
    public boolean isWaterPenalty() {
        return waterPenalty;
    }

    public void setWaterPenalty(boolean waterPenalty) {
        this.waterPenalty = waterPenalty;
    }

    /**
     * Whether the airborne penalty applies: not on ground, speed divided by 5.
     */
    public boolean isAirPenalty() {
        return airPenalty;
    }

    public void setAirPenalty(boolean airPenalty) {
        this.airPenalty = airPenalty;
    }

    /**
     * The final speed: the value set with {@link #setSpeed(float)}, or the base speed with the enabled penalties.
     */
    public float getSpeed() {
        if (speedSet) return speed;
        float result = baseSpeed;
        if (waterPenalty) result *= submergedFactor;
        if (airPenalty) result /= 5.0F;
        return result;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
        this.speedSet = true;
    }
}
