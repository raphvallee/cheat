package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.ChatSendEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    /**
     * Client commands ({@code .help}) are run here and never sent. Other messages fire {@link ChatSendEvent}.
     */
    @Inject(method = "handleChatInput", at = @At("HEAD"), cancellable = true)
    private void cheat$onChatInput(String message, boolean addToHistory, CallbackInfo ci) {
        if (!Client.isReady()) return;
        String trimmed = message.trim();
        if (Client.commands().isCommand(trimmed)) {
            if (addToHistory) Minecraft.getInstance().gui.hud.getChat().addRecentChat(trimmed);
            Client.commands().execute(trimmed);
            ci.cancel();
            return;
        }
        if (Client.events().post(new ChatSendEvent(trimmed)).isCancelled()) ci.cancel();
    }
}
