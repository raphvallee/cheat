package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

/**
 * Fired when the mouse wheel moves over a container screen (ItemScroller: move items by scrolling over them).
 *
 * <p><b>When:</b> on the client thread, at the start of {@code AbstractContainerScreen.mouseScrolled()}, after
 * {@link MouseScrollEvent} and after the sensitivity options were applied. Vanilla uses the wheel over a slot for
 * bundles. Cancel to skip vanilla's handling (subclasses such as the creative inventory may still scroll their
 * list).</p>
 */
public final class ContainerScrollEvent extends CancellableEvent {
    private final AbstractContainerScreen<?> screen;
    private final Slot hoveredSlot;
    private final double horizontal;
    private final double vertical;

    public ContainerScrollEvent(AbstractContainerScreen<?> screen, Slot hoveredSlot, double horizontal, double vertical) {
        this.screen = screen;
        this.hoveredSlot = hoveredSlot;
        this.horizontal = horizontal;
        this.vertical = vertical;
    }

    public AbstractContainerScreen<?> getScreen() {
        return screen;
    }

    /**
     * The slot under the mouse, {@code null} when none.
     */
    public Slot getHoveredSlot() {
        return hoveredSlot;
    }

    public double getHorizontal() {
        return horizontal;
    }

    /**
     * Positive is scrolling up.
     */
    public double getVertical() {
        return vertical;
    }
}
