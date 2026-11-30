package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.KeyInputEvent;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void cheat$onKeyPress(long window, int action, KeyEvent event, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!Client.isReady() || window != mc.getWindow().handle()) return;
        if (Client.events().post(new KeyInputEvent(event.key(), event.keycode(), action, event.modifiers(),
                mc.gui.screen() != null)).isCancelled()) {
            ci.cancel();
        }
    }
}
