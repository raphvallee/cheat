package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

/**
 * Fired when the player clicks a slot in a container screen (ItemScroller, BetterInventory, InventoryCleaner
 * helpers).
 *
 * <p><b>When:</b> on the client thread, at the start of {@code AbstractContainerScreen.slotClicked()}, called by the
 * screen for mouse clicks, drags, double clicks, number keys, drop keys and the creative inventory. Before
 * {@code MultiPlayerGameMode.handleContainerInput} sends {@code ServerboundContainerClickPacket}. Cancel to skip the
 * click. More clicks can be sent with
 * {@link dev.cheat.client.mixin.AbstractContainerScreenAccessor#invokeSlotClicked}.</p>
 *
 * <p>{@link #getSlot()} is {@code null} for clicks outside the slots ({@link #getSlotId()} is then -999 when
 * outside the window, used to drop the carried stack).</p>
 */
public final class ContainerClickEvent extends CancellableEvent {
    private final AbstractContainerScreen<?> screen;
    private final Slot slot;
    private final int slotId;
    private final int button;
    private final ContainerInput input;

    public ContainerClickEvent(AbstractContainerScreen<?> screen, Slot slot, int slotId, int button, ContainerInput input) {
        this.screen = screen;
        this.slot = slot;
        this.slotId = slotId;
        this.button = button;
        this.input = input;
    }

    public AbstractContainerScreen<?> getScreen() {
        return screen;
    }

    public Slot getSlot() {
        return slot;
    }

    /**
     * The slot id the click is sent for (the slot's index when a slot was clicked).
     */
    public int getSlotId() {
        return slot != null ? slot.index : slotId;
    }

    /**
     * Mouse button, hotbar number or drag stage, depending on {@link #getInput()}.
     */
    public int getButton() {
        return button;
    }

    /**
     * The click kind: {@code PICKUP}, {@code QUICK_MOVE} (shift), {@code SWAP} (number keys), {@code CLONE},
     * {@code THROW}, {@code QUICK_CRAFT} (drag), {@code PICKUP_ALL} (double click).
     */
    public ContainerInput getInput() {
        return input;
    }
}
