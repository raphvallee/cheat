package dev.cheat.client.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Slot access of container screens (see {@link dev.cheat.client.event.events.ContainerClickEvent}).
 */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    /**
     * The slot under the mouse, {@code null} when none. Updated every frame.
     */
    @Accessor("hoveredSlot")
    Slot getHoveredSlot();

    /**
     * Clicks a slot like the player would (fires {@link dev.cheat.client.event.events.ContainerClickEvent}).
     * {@code slot} may be {@code null} with {@code slotId} -999 for a click outside the window.
     */
    @Invoker("slotClicked")
    void invokeSlotClicked(Slot slot, int slotId, int button, ContainerInput input);
}
