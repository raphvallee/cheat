package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.ServerConnectEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConnectScreen.class)
public abstract class ConnectScreenMixin {
    @Inject(method = "startConnecting", at = @At("HEAD"), cancellable = true)
    private static void cheat$onConnect(Screen parent, Minecraft minecraft, ServerAddress address, ServerData data,
                                        boolean isQuickPlay, TransferState transferState, CallbackInfo ci) {
        if (Client.isReady() && Client.events().post(
                new ServerConnectEvent(address, data, isQuickPlay, transferState != null)).isCancelled()) {
            ci.cancel();
        }
    }
}
