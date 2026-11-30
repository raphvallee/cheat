package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;

/**
 * Fired before vanilla handles an attack or use click (AutoClicker, FastPlace, Scaffold, MultiActions, trigger bots).
 *
 * <p><b>When:</b> on the client thread, from {@code Minecraft.handleKeybinds()} during the client tick (only with no
 * screen open), at the start of:</p>
 * <ul>
 *     <li>{@link Type#ATTACK}: {@code startAttack()}, once per attack click. Hits the crosshair entity, starts
 *     breaking the crosshair block, or misses. Vanilla returns at once while {@code missTime > 0}.</li>
 *     <li>{@link Type#CONTINUE_ATTACK}: {@code continueAttack(down)}, once per tick. Keeps breaking the crosshair
 *     block while the attack key is held ({@link #isDown()}), or stops breaking.</li>
 *     <li>{@link Type#USE}: {@code startUseItem()}, once per use click and every {@code rightClickDelay} ticks
 *     while the use key is held. Interacts with the crosshair entity or block, or uses the held item.</li>
 * </ul>
 *
 * <p>Cancel to skip the action. To trigger one, call the matching invoker on
 * {@link dev.cheat.client.mixin.MinecraftAccessor} (which fires this event too). The click delays are writable
 * through the same accessor ({@code missTime}, {@code rightClickDelay}).</p>
 */
public final class ClickEvent extends CancellableEvent {
    private final Type type;
    private final boolean down;

    public ClickEvent(Type type, boolean down) {
        this.type = type;
        this.down = down;
    }

    public Type getType() {
        return type;
    }

    /**
     * {@link Type#CONTINUE_ATTACK} only: whether the attack key is held (with no screen and the mouse grabbed).
     * {@code true} for the other types.
     */
    public boolean isDown() {
        return down;
    }

    public enum Type {ATTACK, CONTINUE_ATTACK, USE}
}
