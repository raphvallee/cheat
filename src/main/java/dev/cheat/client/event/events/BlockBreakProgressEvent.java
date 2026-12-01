package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lets modules change how much a block breaks per tick (FastBreak, NoSlowBreak, PacketMine).
 *
 * <p><b>When:</b> on the client thread, once per tick while the attack key keeps breaking the same block, in
 * {@code MultiPlayerGameMode.continueDestroyBlock()}. Not during the 5 tick delay after a break and not in creative.
 * {@link #getDelta()} starts as vanilla's {@code getDestroyProgress()} for this tick (which already applies
 * {@link BreakSpeedEvent}). Vanilla adds it to the progress; at 1 or more the block breaks and
 * {@code STOP_DESTROY_BLOCK} is sent.</p>
 *
 * <p>The instant-break check in {@code startDestroyBlock()} is not covered; change {@link BreakSpeedEvent} for it.
 * The server measures the break time itself and rejects breaks that finish much too early. To finish at a given
 * progress (for example 0.7 for FastBreak), set the delta to {@code 1 - getProgress()} once the progress is
 * reached.</p>
 */
public final class BlockBreakProgressEvent extends Event {
    private final BlockPos pos;
    private final BlockState state;
    private final float progress;
    private float delta;

    public BlockBreakProgressEvent(BlockPos pos, BlockState state, float progress, float delta) {
        this.pos = pos;
        this.state = state;
        this.progress = progress;
        this.delta = delta;
    }

    public BlockPos getPos() {
        return pos;
    }

    public BlockState getState() {
        return state;
    }

    /**
     * The progress before this tick, 0 to 1.
     */
    public float getProgress() {
        return progress;
    }

    /**
     * The progress added this tick.
     */
    public float getDelta() {
        return delta;
    }

    public void setDelta(float delta) {
        this.delta = delta;
    }
}
