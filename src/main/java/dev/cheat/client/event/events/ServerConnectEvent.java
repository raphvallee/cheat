package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

/**
 * Fired when the client starts connecting to a server (AutoReconnect remembering the last server, server-specific
 * configs, proxies).
 *
 * <p><b>When:</b> on the client thread, at the start of {@code ConnectScreen.startConnecting()}: joining from the
 * server list, direct connect, quick play ({@code --quickPlayMultiplayer}) and server transfers
 * ({@link #isTransfer()}). Before the current world is left. Singleplayer worlds do not connect this way.</p>
 *
 * <p>Cancel to not connect (the current screen stays).</p>
 */
public final class ServerConnectEvent extends CancellableEvent {
    private final ServerAddress address;
    private final ServerData server;
    private final boolean quickPlay;
    private final boolean transfer;

    public ServerConnectEvent(ServerAddress address, ServerData server, boolean quickPlay, boolean transfer) {
        this.address = address;
        this.server = server;
        this.quickPlay = quickPlay;
        this.transfer = transfer;
    }

    /**
     * Host and port as parsed from the entry, before the SRV lookup.
     */
    public ServerAddress getAddress() {
        return address;
    }

    /**
     * The server list entry (name, address, resource pack setting).
     */
    public ServerData getServer() {
        return server;
    }

    public boolean isQuickPlay() {
        return quickPlay;
    }

    /**
     * Whether the server sent the player to this one ({@code ClientboundTransferPacket}).
     */
    public boolean isTransfer() {
        return transfer;
    }
}
