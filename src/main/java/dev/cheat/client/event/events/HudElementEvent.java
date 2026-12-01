package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Fired before vanilla draws an element of the in-game HUD. Cancel it to hide the element; draw a replacement with
 * {@link #getGraphics()} if needed.
 *
 * <p><b>When:</b> every frame with the HUD shown, in {@code Hud.extractRenderState()}, right before the element.
 * {@link Render2DEvent} still fires after the whole HUD.</p>
 * <ul>
 *     <li>{@link Element#CROSSHAIR}: {@code Hud.extractCrosshair} (also the attack indicator under it).</li>
 *     <li>{@link Element#STATUS_EFFECTS}: the effect icons, top right ({@code Hud.extractEffects}).</li>
 *     <li>{@link Element#BOSS_BAR}: {@code Hud.extractBossOverlay}.</li>
 *     <li>{@link Element#SCOREBOARD}: the sidebar ({@code Hud.extractScoreboardSidebar}).</li>
 *     <li>{@link Element#ACTION_BAR}: the message above the hotbar ({@code Hud.extractOverlayMessage}).</li>
 *     <li>{@link Element#TITLE}: title and subtitle ({@code Hud.extractTitle}).</li>
 *     <li>{@link Element#TAB_LIST}: the player list ({@code Hud.extractTabList}). Fired every frame, also while the
 *     list key is not held; vanilla decides after the event whether to show it. Cancel to hide it, or to draw a
 *     custom list while {@code mc.options.keyPlayerList.isDown()}.</li>
 * </ul>
 */
public final class HudElementEvent extends CancellableEvent {
    private final Element element;
    private final GuiGraphicsExtractor graphics;

    public HudElementEvent(Element element, GuiGraphicsExtractor graphics) {
        this.element = element;
        this.graphics = graphics;
    }

    public Element getElement() {
        return element;
    }

    public GuiGraphicsExtractor getGraphics() {
        return graphics;
    }

    public enum Element {CROSSHAIR, STATUS_EFFECTS, BOSS_BAR, SCOREBOARD, ACTION_BAR, TITLE, TAB_LIST}
}
