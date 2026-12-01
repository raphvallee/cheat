package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;

/**
 * Lets modules keep more (or fewer) chat messages than vanilla's 100 (BetterChat infinite history).
 *
 * <p><b>When:</b> on the client thread, each time {@code ChatComponent} trims its lists after adding a message:
 * once for the wrapped display lines ({@code addMessageToDisplayQueue}) and once for the messages
 * ({@code addMessageToQueue}). Also when the chat is rewrapped (resize, scale change). {@link #getLimit()} starts at
 * 100. The sent-message history (arrow up) keeps its own limit of 100.</p>
 */
public final class ChatHistoryLimitEvent extends Event {
    private int limit;

    public ChatHistoryLimitEvent(int limit) {
        this.limit = limit;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }
}
