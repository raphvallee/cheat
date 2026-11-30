package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.PacketReceiveEvent;
import dev.cheat.client.event.events.PacketSendEvent;
import dev.cheat.client.util.PacketUtil;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public abstract class ConnectionMixin {
    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",
            at = @At("HEAD"), cancellable = true)
    private void cheat$onPacketSend(Packet<?> packet, ChannelFutureListener listener, boolean flush, CallbackInfo ci) {
        // Singleplayer also runs server-side connections in this JVM; only look at the client's own connection.
        Connection connection = (Connection) (Object) this;
        if (!Client.isReady() || connection.getSending() != PacketFlow.SERVERBOUND || PacketUtil.isSilent()) return;
        if (Client.events().post(new PacketSendEvent(packet)).isCancelled()) ci.cancel();
    }

    /**
     * Runs on the Netty network thread, before the packet is queued for the client thread. Bundled packets
     * reach this as one bundle; {@link ClientPacketListenerMixin} posts their sub-packets one by one.
     */
    @Inject(method = "channelRead0", at = @At("HEAD"), cancellable = true)
    private void cheat$onPacketReceive(ChannelHandlerContext context, Packet<?> packet, CallbackInfo ci) {
        Connection connection = (Connection) (Object) this;
        if (!Client.isReady() || connection.getReceiving() != PacketFlow.CLIENTBOUND) return;
        if (Client.events().post(new PacketReceiveEvent(packet)).isCancelled()) ci.cancel();
    }
}
