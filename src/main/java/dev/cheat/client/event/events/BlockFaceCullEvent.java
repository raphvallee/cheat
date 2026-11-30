package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Decides whether one face of a block model is drawn. Vanilla skips faces hidden by the neighbor block; with XRay
 * the neighbor may be hidden ({@link BlockVisibilityEvent}), so the face must be drawn anyway.
 *
 * <p><b>When:</b> while a chunk section mesh is built, in {@code ModelBlockRenderer.shouldRenderFace()}, for each
 * cullable face of a visible block model. {@link #isDraw()} starts as vanilla's answer. Only posted when a handler
 * is subscribed. Fluid faces use their own culling and are not affected.</p>
 *
 * <p><b>Threading and rebuild:</b> same rules as {@link BlockVisibilityEvent}: worker threads, no world access,
 * call {@link dev.cheat.client.util.RenderUtil#reloadChunks()} when the rule changes.</p>
 */
public final class BlockFaceCullEvent extends Event {
    private final BlockState state;
    private final BlockState neighborState;
    private final Direction direction;
    private final BlockPos neighborPos;
    private boolean draw;

    public BlockFaceCullEvent(BlockState state, BlockState neighborState, Direction direction, BlockPos neighborPos,
                              boolean draw) {
        this.state = state;
        this.neighborState = neighborState;
        this.direction = direction;
        this.neighborPos = neighborPos;
        this.draw = draw;
    }

    public BlockState getState() {
        return state;
    }

    /**
     * The block on the other side of the face.
     */
    public BlockState getNeighborState() {
        return neighborState;
    }

    /**
     * Direction from the block to the neighbor.
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Position of the neighbor. Mutable and reused by vanilla: copy it with {@code immutable()} to keep it.
     */
    public BlockPos getNeighborPos() {
        return neighborPos;
    }

    public boolean isDraw() {
        return draw;
    }

    public void setDraw(boolean draw) {
        this.draw = draw;
    }
}
