package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Lets modules give fluid blocks a collision shape for the local player, so it can walk on water or lava (Jesus).
 *
 * <p><b>When:</b> every time the local player's movement asks a fluid block ({@code LiquidBlock}: water, lava) for
 * its collision shape, in {@code LiquidBlock.getCollisionShape()}. {@link #getShape()} starts as vanilla's shape:
 * usually empty, a surface only for entities that can stand on that fluid (striders on lava).</p>
 *
 * <p>Set {@link Shapes#block()} for a full block, or a lower box to stand at the fluid surface. Waterlogged blocks
 * are not {@code LiquidBlock}s and keep their own shape. Vanilla still treats the player as in the fluid when it
 * is inside it (swimming, slowdown); only the collision changes.</p>
 */
public final class FluidCollisionEvent extends Event {
    private final BlockState state;
    private final BlockPos pos;
    private VoxelShape shape;

    public FluidCollisionEvent(BlockState state, BlockPos pos, VoxelShape shape) {
        this.state = state;
        this.pos = pos;
        this.shape = shape;
    }

    /**
     * The fluid block state. {@code getFluidState()} gives the fluid and its level.
     */
    public BlockState getState() {
        return state;
    }

    /**
     * The block position. May be mutable and reused by vanilla: copy it with {@code immutable()} to keep it.
     */
    public BlockPos getPos() {
        return pos;
    }

    public VoxelShape getShape() {
        return shape;
    }

    public void setShape(VoxelShape shape) {
        this.shape = shape;
    }
}
