package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.KeyMapping;

/**
 * Lets modules hold or release a key binding as the game sees it (AutoBow, AutoBuff, SmartEat, AutoBreak,
 * ProjectileAimbot).
 *
 * <p><b>When:</b> every time vanilla or a module reads {@code KeyMapping.isDown()}, mostly on the client thread
 * (several times per tick and per frame). {@link #isDown()} starts as the physical state. Only built while a handler
 * is subscribed.</p>
 *
 * <p>Holding a binding here acts like holding the key: {@code KeyboardInput.tick} reads the movement keys, sneak and
 * sprint from it, {@code Minecraft.handleKeybinds} keeps using an item and keeps breaking a block while use / attack
 * are held. A held key does not produce clicks: the single actions (one attack, one use, opening the inventory) come
 * from {@code consumeClick()}. Add clicks with {@link dev.cheat.client.mixin.KeyMappingAccessor#setClickCount}.</p>
 *
 * <p>Toggle bindings (toggle sneak / sprint) flip relative to {@code isDown()}, so a value forced here also becomes
 * the base of the next toggle.</p>
 */
public final class KeyBindingEvent extends Event {
    private final KeyMapping key;
    private boolean down;

    public KeyBindingEvent(KeyMapping key, boolean down) {
        this.key = key;
        this.down = down;
    }

    /**
     * The binding, compare with {@code mc.options.keyUse} etc.
     */
    public KeyMapping getKey() {
        return key;
    }

    public boolean isDown() {
        return down;
    }

    public void setDown(boolean down) {
        this.down = down;
    }
}
