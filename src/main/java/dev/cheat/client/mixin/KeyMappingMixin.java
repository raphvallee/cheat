package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.KeyBindingEvent;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
    @ModifyReturnValue(method = "isDown", at = @At("RETURN"))
    private boolean cheat$onIsDown(boolean down) {
        if (!Client.hasListeners(KeyBindingEvent.class)) return down;
        return Client.events().post(new KeyBindingEvent((KeyMapping) (Object) this, down)).isDown();
    }
}
