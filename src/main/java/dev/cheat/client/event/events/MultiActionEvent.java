package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;

/**
 * Lets modules allow actions that vanilla blocks while another one runs (MultiActions).
 *
 * <p><b>When:</b> on the client thread, during {@code Minecraft.handleKeybinds()} (client tick, no screen open):</p>
 * <ul>
 *     <li>{@link Action#USE_WHILE_BREAKING}: at the start of {@code startUseItem()}, which does nothing while a
 *     block is being broken ({@code gameMode.isDestroying()}). Only fired while breaking.</li>
 *     <li>{@link Action#BREAK_WHILE_USING}: in {@code continueAttack()}, which does not continue breaking while an
 *     item is used. Only fired while using an item.</li>
 *     <li>{@link Action#ATTACK_WHILE_USING}: once per tick while an item is used, before vanilla throws the
 *     pending attack clicks away. When allowed, each pending click runs {@code startAttack()} instead (and fires
 *     {@link ClickEvent}).</li>
 * </ul>
 *
 * <p>{@link #isAllowed()} starts as {@code false} (vanilla). The server receives both actions; some anti-cheats
 * flag that.</p>
 */
public final class MultiActionEvent extends Event {
    private final Action action;
    private boolean allowed;

    public MultiActionEvent(Action action) {
        this.action = action;
    }

    public Action getAction() {
        return action;
    }

    public boolean isAllowed() {
        return allowed;
    }

    public void setAllowed(boolean allowed) {
        this.allowed = allowed;
    }

    public enum Action {USE_WHILE_BREAKING, BREAK_WHILE_USING, ATTACK_WHILE_USING}
}
