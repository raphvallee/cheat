package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Lets modules hide or recolor the outline of the block under the crosshair (BlockOutline, Scaffold hiding it).
 *
 * <p><b>When:</b> every frame on the render thread with a targeted block, at the start of
 * {@code LevelRenderer.submitBlockOutline()}. Cancel to draw no outline (draw your own with {@link Render3DEvent}).
 * The color and line width apply to the main outline; the "High Contrast Block Outline" option also draws a black
 * outline under it, which keeps its color.</p>
 */
public final class BlockOutlineEvent extends CancellableEvent {
    private final BlockPos pos;
    private final VoxelShape shape;
    private int color;
    private float width;

    public BlockOutlineEvent(BlockPos pos, VoxelShape shape, int color, float width) {
        this.pos = pos;
        this.shape = shape;
        this.color = color;
        this.width = width;
    }

    public BlockPos getPos() {
        return pos;
    }

    /**
     * The outline shape, relative to {@link #getPos()}.
     */
    public VoxelShape getShape() {
        return shape;
    }

    /**
     * ARGB color, vanilla's {@code 0x66000000} (or light blue with high contrast).
     */
    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    /**
     * Line width in pixels.
     */
    public float getWidth() {
        return width;
    }

    public void setWidth(float width) {
        this.width = width;
    }
}
