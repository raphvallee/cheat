package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;

/**
 * Fired for every mouse wheel movement over the game window (CameraClip, Zoom, scroll-to-change settings).
 *
 * <p><b>When:</b> on the client thread, at the start of {@code MouseHandler.onScroll()}, before vanilla scrolls the
 * open screen, the hotbar selection or the spectator menu / flying speed. Cancel to skip all of them, for example to
 * use the wheel for zooming without changing the hotbar slot.</p>
 *
 * <p>The offsets are the raw values from GLFW: vanilla still applies the "discrete scrolling" and "scroll
 * sensitivity" options after this event. Positive {@link #getVertical()} is scrolling up.</p>
 */
public final class MouseScrollEvent extends CancellableEvent {
    private final double horizontal;
    private final double vertical;
    private final boolean inScreen;

    public MouseScrollEvent(double horizontal, double vertical, boolean inScreen) {
        this.horizontal = horizontal;
        this.vertical = vertical;
        this.inScreen = inScreen;
    }

    public double getHorizontal() {
        return horizontal;
    }

    public double getVertical() {
        return vertical;
    }

    /**
     * Whether a screen (inventory, chat, ClickGUI, ...) receives the scroll instead of the hotbar.
     */
    public boolean isInScreen() {
        return inScreen;
    }
}
