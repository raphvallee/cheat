package dev.cheat.client.event.events;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cheat.client.event.CancellableEvent;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * Fired before an item model is submitted for drawing, anywhere: first person, third person, dropped items, item
 * frames, the GUI (ItemChams, glint and glow effects).
 *
 * <p><b>When:</b> on the render thread, at the start of {@code ItemStackRenderState.submit()}. Hot (every item
 * drawn each frame). Only built while a handler is subscribed. {@link #getContext()} tells where the item is drawn,
 * for example {@code FIRST_PERSON_RIGHT_HAND} or {@code GUI}.</p>
 *
 * <p>Cancel to skip the item, then submit your own geometry with {@link #getCollector()} and
 * {@link #getPoseStack()} (already transformed for the item). The light and overlay values and the outline color
 * (the glowing effect; 0 for none) are writable. {@link HeldItemRenderEvent} moves first-person items.</p>
 */
public final class ItemModelSubmitEvent extends CancellableEvent {
    private final ItemStackRenderState state;
    private final ItemDisplayContext context;
    private final PoseStack poseStack;
    private final SubmitNodeCollector collector;
    private int light;
    private int overlay;
    private int outlineColor;

    public ItemModelSubmitEvent(ItemStackRenderState state, ItemDisplayContext context, PoseStack poseStack,
                                SubmitNodeCollector collector, int light, int overlay, int outlineColor) {
        this.state = state;
        this.context = context;
        this.poseStack = poseStack;
        this.collector = collector;
        this.light = light;
        this.overlay = overlay;
        this.outlineColor = outlineColor;
    }

    public ItemStackRenderState getState() {
        return state;
    }

    public ItemDisplayContext getContext() {
        return context;
    }

    public PoseStack getPoseStack() {
        return poseStack;
    }

    public SubmitNodeCollector getCollector() {
        return collector;
    }

    /**
     * Packed light coordinates ({@code LightCoordsUtil}); {@code 0xF000F0} is full brightness.
     */
    public int getLight() {
        return light;
    }

    public void setLight(int light) {
        this.light = light;
    }

    public int getOverlay() {
        return overlay;
    }

    public void setOverlay(int overlay) {
        this.overlay = overlay;
    }

    public int getOutlineColor() {
        return outlineColor;
    }

    public void setOutlineColor(int outlineColor) {
        this.outlineColor = outlineColor;
    }
}
