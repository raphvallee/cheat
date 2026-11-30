package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.PacketReceiveEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    /**
     * A bundle arrives on the Netty thread as a single packet, then vanilla re-schedules
     * {@code handleBundlePacket} on the client thread. On that second call (client thread) each sub-packet is
     * posted as its own {@link PacketReceiveEvent} and handled here instead of in vanilla, so single
     * sub-packets can be cancelled. The first call (Netty thread) is left alone: vanilla only re-schedules it.
     */
    @Inject(method = "handleBundlePacket", at = @At("HEAD"), cancellable = true)
    private void cheat$onBundlePacket(ClientboundBundlePacket bundle, CallbackInfo ci) {
        if (!Client.isReady() || !Minecraft.getInstance().isSameThread()) return;
        ClientPacketListener listener = (ClientPacketListener) (Object) this;
        for (Packet<? super ClientGamePacketListener> packet : bundle.subPackets()) {
            if (!Client.events().post(new PacketReceiveEvent(packet)).isCancelled()) packet.handle(listener);
        }
        ci.cancel();
    }
}
