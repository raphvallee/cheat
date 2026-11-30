package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.ContainerClickEvent;
import dev.cheat.client.event.events.ContainerScrollEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Shadow
    protected Slot hoveredSlot;

    /**
     * The overload with the button number; the one with a {@code MouseButtonEvent} delegates to it.
     */
    @Inject(method = "slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ContainerInput;)V",
            at = @At("HEAD"), cancellable = true)
    private void cheat$onSlotClick(Slot slot, int slotId, int button, ContainerInput input, CallbackInfo ci) {
        if (Client.isReady() && Client.events().post(new ContainerClickEvent((AbstractContainerScreen<?>) (Object) this,
                slot, slotId, button, input)).isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void cheat$onScroll(double x, double y, double scrollX, double scrollY, CallbackInfoReturnable<Boolean> cir) {
        if (Client.isReady() && Client.events().post(new ContainerScrollEvent((AbstractContainerScreen<?>) (Object) this,
                hoveredSlot, scrollX, scrollY)).isCancelled()) {
            cir.setReturnValue(true);
        }
    }
}
