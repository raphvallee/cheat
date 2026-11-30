package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.gui.screens.Screen;

/**
 * Decides whether the open screen stays open while the player stands in a nether portal (PortalMenu). Vanilla closes
 * every screen that does not allow it (inventories, chat, menus).
 *
 * <p><b>When:</b> every tick while the player is inside a portal with a screen open, in
 * {@code LocalPlayer.handlePortalTransitionEffect()} (from {@code aiStep}), where vanilla asks
 * {@code Screen.isAllowedInPortal()}. {@link #isAllowed()} starts as that answer. When it is {@code false}, vanilla
 * closes the screen (and the container on the server).</p>
 */
public final class PortalScreenEvent extends Event {
    private final Screen screen;
    private boolean allowed;

    public PortalScreenEvent(Screen screen, boolean allowed) {
        this.screen = screen;
        this.allowed = allowed;
    }

    public Screen getScreen() {
        return screen;
    }

    public boolean isAllowed() {
        return allowed;
    }

    public void setAllowed(boolean allowed) {
        this.allowed = allowed;
    }
}
