package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.MouseInputEvent;
import dev.cheat.client.event.events.MouseScrollEvent;
import dev.cheat.client.event.events.MouseTurnEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.player.LocalPlayer;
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

    @WrapOperation(method = "turnPlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void cheat$onMouseTurn(LocalPlayer player, double deltaX, double deltaY, Operation<Void> original) {
        if (!Client.isReady()) {
            original.call(player, deltaX, deltaY);
            return;
        }
        MouseTurnEvent event = Client.events().post(new MouseTurnEvent(deltaX, deltaY));
        if (!event.isCancelled()) original.call(player, event.getDeltaX(), event.getDeltaY());
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void cheat$onScroll(long handle, double xoffset, double yoffset, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!Client.isReady() || handle == 0L || handle != mc.getWindow().handle()) return;
        boolean inScreen = mc.gui.overlay() != null || mc.gui.screen() != null;
        if (Client.events().post(new MouseScrollEvent(xoffset, yoffset, inScreen)).isCancelled()) ci.cancel();
    }
}
