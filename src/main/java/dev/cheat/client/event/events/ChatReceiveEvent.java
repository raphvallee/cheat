package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;

/**
 * Fired for every message added to the chat window (BetterChat anti-spam stacking, chat filters, timestamps,
 * auto-replies).
 *
 * <p><b>When:</b> on the client thread, at the start of {@code ChatComponent.addMessage()}: player chat after
 * vanilla's chat queue and signature checks, system messages from the server, and client messages (including the
 * client's own {@code ChatUtil} output). Before the message is logged and filtered by the chat visibility options.
 * Action bar messages and messages hidden by the chat settings never reach it; the raw packets are in
 * {@link PacketReceiveEvent} (Netty thread).</p>
 *
 * <p>Cancel to drop the message. {@link #setMessage(Component)} replaces the text that is shown, logged and kept in
 * the history. For anti-spam stacking, remove the previous copy through
 * {@link dev.cheat.client.mixin.ChatComponentAccessor} and append a counter here. The history length is
 * {@link ChatHistoryLimitEvent}.</p>
 */
public final class ChatReceiveEvent extends CancellableEvent {
    private final GuiMessageSource source;
    private final MessageSignature signature;
    private final GuiMessageTag tag;
    private Component message;

    public ChatReceiveEvent(Component message, MessageSignature signature, GuiMessageSource source, GuiMessageTag tag) {
        this.message = message;
        this.signature = signature;
        this.source = source;
        this.tag = tag;
    }

    public Component getMessage() {
        return message;
    }

    public void setMessage(Component message) {
        this.message = message;
    }

    /**
     * {@code PLAYER}, {@code SYSTEM_SERVER} or {@code SYSTEM_CLIENT}.
     */
    public GuiMessageSource getSource() {
        return source;
    }

    /**
     * The signature of signed player chat, otherwise {@code null}. The server uses it to delete messages.
     */
    public MessageSignature getSignature() {
        return signature;
    }

    /**
     * The indicator at the left of the message (not secure, modified, system), may be {@code null}.
     */
    public GuiMessageTag getTag() {
        return tag;
    }
}
