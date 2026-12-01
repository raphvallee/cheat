package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.EnvironmentAttributeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnvironmentAttributeProbe.class)
public abstract class EnvironmentAttributeProbeMixin {
    /**
     * Common code: only the main camera's probe fires the event.
     */
    @ModifyReturnValue(method = "getValue", at = @At("RETURN"))
    private Object cheat$onAttribute(Object value, @Local(argsOnly = true) EnvironmentAttribute<?> attribute) {
        if (!Client.hasListeners(EnvironmentAttributeEvent.class)
                || (Object) this != Minecraft.getInstance().gameRenderer.mainCamera().attributeProbe()) {
            return value;
        }
        return Client.events().post(new EnvironmentAttributeEvent(attribute, value)).getValue();
    }
}
