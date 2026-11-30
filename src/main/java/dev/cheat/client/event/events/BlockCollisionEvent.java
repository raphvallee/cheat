package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Lets modules change the collision shape of blocks for the local player only: walk on or through blocks, or add
 * walls (AvoidHazards, BlockWalk, Phase, AntiVoid, Spider, AirJump).
 *
 * <p><b>When:</b> every time a block's collision shape is asked for with the local player's collision context, in
 * {@code BlockBehaviour.BlockStateBase.getCollisionShape(level, pos, context)}: the player's movement collisions,
 * stepping, the free-space checks for poses and sprinting, and the on-ground checks. Hot: many blocks per tick.
 * Only built while a handler is subscribed. Other entities and the context-free shape cache are not affected.</p>
 *
 * <p>Thread: the shape method also runs for every entity on the integrated server thread in singleplayer; the
 * local player's context only exists on the client thread, so handlers run there. {@link FluidCollisionEvent} runs
 * first for fluids.</p>
 *
 * <p>Use {@code Shapes.block()} for a full block and {@code Shapes.empty()} for no collision. The server keeps
 * its own shapes: walking through blocks is corrected, standing on air may be flagged.</p>
 */
public final class BlockCollisionEvent extends Event {
    private final BlockState state;
    private final BlockPos pos;
    private VoxelShape shape;

    public BlockCollisionEvent(BlockState state, BlockPos pos, VoxelShape shape) {
        this.state = state;
        this.pos = pos;
        this.shape = shape;
    }

    public BlockState getState() {
        return state;
    }

    /**
     * The block position. Vanilla may pass a mutable position that is reused: copy it with
     * {@code pos.immutable()} to keep it.
     */
    public BlockPos getPos() {
        return pos;
    }

    /**
     * The shape relative to the block position.
     */
    public VoxelShape getShape() {
        return shape;
    }

    public void setShape(VoxelShape shape) {
        this.shape = shape;
    }
}
