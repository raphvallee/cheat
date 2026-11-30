package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.ChatHistoryLimitEvent;
import dev.cheat.client.event.events.ChatReceiveEvent;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {
    @WrapMethod(method = "addMessage")
    private void cheat$onChatReceive(Component contents, MessageSignature signature, GuiMessageSource source,
                                     GuiMessageTag tag, Operation<Void> original) {
        if (!Client.isReady()) {
            original.call(contents, signature, source, tag);
            return;
        }
        ChatReceiveEvent event = Client.events().post(new ChatReceiveEvent(contents, signature, source, tag));
        if (!event.isCancelled()) original.call(event.getMessage(), signature, source, tag);
    }

    @ModifyExpressionValue(method = {"addMessageToDisplayQueue", "addMessageToQueue"},
            at = @At(value = "CONSTANT", args = "intValue=100"))
    private int cheat$onHistoryLimit(int limit) {
        return Client.isReady() ? Client.events().post(new ChatHistoryLimitEvent(limit)).getLimit() : limit;
    }
}
