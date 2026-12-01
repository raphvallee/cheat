package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.PerspectiveEvent;
import net.minecraft.client.CameraType;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Options.class)
public abstract class OptionsMixin {
    @ModifyReturnValue(method = "getCameraType", at = @At("RETURN"))
    private CameraType cheat$onCameraType(CameraType type) {
        if (!Client.hasListeners(PerspectiveEvent.class)) return type;
        return Client.events().post(new PerspectiveEvent(type)).getType();
    }
}
