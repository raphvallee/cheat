package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Decides whether a block is drawn in the world (XRay). A hidden block is treated as air by the chunk mesh: no
 * model, no fluid, no block entity, and it does not block the view for section occlusion culling.
 *
 * <p><b>When:</b> for every non-air block while a chunk section mesh is built, in
 * {@code SectionCompiler.compile()}. Only posted when a handler is subscribed.</p>
 *
 * <p><b>Threading:</b> section meshes are built on the section compile worker threads, several at a time.
 * Handlers must be thread-safe and fast, and must not touch the world: use the given state and position only.</p>
 *
 * <p><b>Rebuild:</b> meshes are cached. After the rule changes (module toggled, setting changed), call
 * {@link dev.cheat.client.util.RenderUtil#reloadChunks()} so every section is rebuilt.</p>
 *
 * @see BlockFaceCullEvent
 */
public final class BlockVisibilityEvent extends Event {
    private final BlockState state;
    private final BlockPos pos;
    private boolean visible = true;

    public BlockVisibilityEvent(BlockState state, BlockPos pos) {
        this.state = state;
        this.pos = pos;
    }

    public BlockState getState() {
        return state;
    }

    /**
     * The block position. Mutable and reused by vanilla: copy it with {@code immutable()} to keep it.
     */
    public BlockPos getPos() {
        return pos;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }
}
