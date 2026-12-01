package dev.cheat.client.mixin;

import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

/**
 * Chat history of {@link ChatComponent}, for anti-spam stacking (see
 * {@link dev.cheat.client.event.events.ChatReceiveEvent}).
 */
@Mixin(ChatComponent.class)
public interface ChatComponentAccessor {
    /**
     * Every kept message, newest first. Call {@link #invokeRefreshTrimmedMessages()} after removing entries.
     */
    @Accessor("allMessages")
    List<GuiMessage> getAllMessages();

    /**
     * The wrapped lines shown on screen, newest first, rebuilt from {@link #getAllMessages()}.
     */
    @Accessor("trimmedMessages")
    List<GuiMessage.Line> getTrimmedMessages();

    @Invoker("refreshTrimmedMessages")
    void invokeRefreshTrimmedMessages();
}
