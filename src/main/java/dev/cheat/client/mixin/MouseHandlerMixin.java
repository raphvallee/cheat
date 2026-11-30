package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.MouseInputEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void cheat$onMouseButton(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!Client.isReady() || window != mc.getWindow().handle()) return;
        if (Client.events().post(new MouseInputEvent(info.button(), action, info.modifiers(),
                mc.gui.screen() != null)).isCancelled()) {
            ci.cancel();
        }
    }
}
