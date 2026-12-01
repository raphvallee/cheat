package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.WorldTimeEvent;
import net.minecraft.client.ClientClockManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientClockManager.ClientClockInstance.class)
public abstract class ClientClockInstanceMixin {
    @ModifyReturnValue(method = "totalTicks", at = @At("RETURN"))
    private long cheat$onWorldTime(long ticks) {
        if (!Client.hasListeners(WorldTimeEvent.class)) return ticks;
        return Client.events().post(new WorldTimeEvent(ticks)).getTime();
    }
}
