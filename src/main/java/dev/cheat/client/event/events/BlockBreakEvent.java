package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * Fired when the player starts or aborts breaking a block (AutoTool, AbortBreaking, Fucker, Nuker, PacketMine).
 *
 * <p><b>When:</b> on the client thread, in {@code MultiPlayerGameMode}, called from {@code Minecraft.startAttack()} /
 * {@code continueAttack()} or a module:</p>
 * <ul>
 *     <li>{@link Type#START}: at the start of {@code startDestroyBlock()}, before {@code START_DESTROY_BLOCK} is
 *     sent (and before an older break is aborted). Also fired when {@code continueDestroyBlock()} moves on to
 *     another block or the held item changed. Cancel to not start; the method returns {@code false}.</li>
 *     <li>{@link Type#ABORT}: at the start of {@code stopDestroyBlock()} while a block is being broken, before
 *     {@code ABORT_DESTROY_BLOCK} is sent and the progress is reset. Vanilla calls it when the attack key is
 *     released, the crosshair leaves the block, or the game pauses. Cancel to keep breaking on the server
 *     (AbortBreaking); the client keeps its progress too. {@link #getDirection()} is {@code null}.</li>
 * </ul>
 *
 * <p>The progress while breaking is {@link BlockBreakProgressEvent} and the speed {@link BreakSpeedEvent}. The
 * progress and the 5 tick delay between two breaks are writable through
 * {@link dev.cheat.client.mixin.MultiPlayerGameModeAccessor}.</p>
 */
public final class BlockBreakEvent extends CancellableEvent {
    private final Type type;
    private final BlockPos pos;
    private final Direction direction;

    public BlockBreakEvent(Type type, BlockPos pos, Direction direction) {
        this.type = type;
        this.pos = pos;
        this.direction = direction;
    }

    public Type getType() {
        return type;
    }

    public BlockPos getPos() {
        return pos;
    }

    /**
     * The face being hit, {@code null} for {@link Type#ABORT}.
     */
    public Direction getDirection() {
        return direction;
    }

    public enum Type {START, ABORT}
}
