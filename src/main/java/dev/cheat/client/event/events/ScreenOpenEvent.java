package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;
import net.minecraft.client.gui.screens.Screen;

/**
 * Fired before the game opens, replaces or closes a screen (InventoryMove helpers, AutoRespawn, NoGuiClose, custom
 * menus replacing vanilla ones).
 *
 * <p><b>When:</b> on the client thread, at the start of {@code Gui.setScreen()}, before the old screen is removed.
 * {@code mc.gui.screen()} is still the old screen. {@link #getScreen()} is {@code null} when the current screen
 * closes; vanilla then shows the title screen (no world), the death screen, or the chat screen it saved.</p>
 *
 * <p>Cancel to keep the current screen. {@link #setScreen(Screen)} opens another screen instead (or closes with
 * {@code null}). Screens opened by the server (containers) and by key presses go through here too; cancelling a
 * container screen leaves the container open on the server.</p>
 */
public final class ScreenOpenEvent extends CancellableEvent {
    private Screen screen;

    public ScreenOpenEvent(Screen screen) {
        this.screen = screen;
    }

    /**
     * The screen to open, {@code null} to close the current one.
     */
    public Screen getScreen() {
        return screen;
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }
}
