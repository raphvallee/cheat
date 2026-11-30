package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Fired when a block slows the player down by trapping it (NoWeb, NoSlow on berry bushes and powder snow).
 *
 * <p><b>When:</b> on the client thread, in {@code Entity.makeStuckInBlock()} for the local player, called from the
 * block's {@code entityInside()} during the player's block checks after moving, every tick inside the block:
 * cobweb (0.25, 0.05, 0.25; weaving makes it 0.5, 0.25, 0.5), sweet berry bush (0.8, 0.75, 0.8) and powder snow
 * (0.9, 1.5, 0.9). Not called while creative flying.</p>
 *
 * <p>The multiplier is stored and applied to the movement in the next {@code Entity.move()}, which also resets the
 * velocity to zero. Cancel to ignore the block; it also keeps the fall distance (vanilla resets it).
 * {@code (1, 1, 1)} still stops the velocity once per tick.</p>
 */
public final class StuckInBlockEvent extends CancellableEvent {
    private final LocalPlayer player;
    private final BlockState state;
    private Vec3 multiplier;

    public StuckInBlockEvent(LocalPlayer player, BlockState state, Vec3 multiplier) {
        this.player = player;
        this.state = state;
        this.multiplier = multiplier;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    public BlockState getState() {
        return state;
    }

    /**
     * The factor for the next movement, per axis.
     */
    public Vec3 getMultiplier() {
        return multiplier;
    }

    public void setMultiplier(Vec3 multiplier) {
        this.multiplier = multiplier;
    }
}
