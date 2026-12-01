package dev.cheat.client.mixin;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Pending clicks of a key binding. Each click is one action in {@code Minecraft.handleKeybinds} (one attack, one use,
 * one hotbar switch). Raising the count simulates a press of the key.
 */
@Mixin(KeyMapping.class)
public interface KeyMappingAccessor {
    @Accessor("clickCount")
    int getClickCount();

    @Accessor("clickCount")
    void setClickCount(int clickCount);
}
