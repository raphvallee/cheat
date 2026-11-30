package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;

/**
 * Lets modules allow jumping while not on the ground (AirJump).
 *
 * <p><b>When:</b> on the client thread, in {@code LivingEntity.aiStep()} for the local player, every tick the jump
 * key is held and the player is not swimming in deep water or lava (those branches swim up instead). It replaces the
 * {@code onGround()} part of vanilla's jump check
 * {@code (onGround() || in shallow water) && noJumpDelay == 0}. {@link #isOnGround()} starts as the real state.</p>
 *
 * <p>Holding the key in the air jumps again every 10 ticks ({@code noJumpDelay}, writable through
 * {@link dev.cheat.client.mixin.LivingEntityAccessor}). The jump then fires {@link JumpEvent}. The server sees an
 * air jump as flying.</p>
 */
public final class JumpGroundEvent extends Event {
    private final LocalPlayer player;
    private boolean onGround;

    public JumpGroundEvent(LocalPlayer player, boolean onGround) {
        this.player = player;
        this.onGround = onGround;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    /**
     * Whether the jump check treats the player as on ground.
     */
    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }
}
