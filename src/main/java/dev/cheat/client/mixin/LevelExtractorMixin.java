package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.EntityCullEvent;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {
    @ModifyReturnValue(method = "isEntityVisible", at = @At("RETURN"))
    private boolean cheat$onEntityCull(boolean visible, @Local(argsOnly = true) Entity entity) {
        if (!Client.hasListeners(EntityCullEvent.class)) return visible;
        return Client.events().post(new EntityCullEvent(entity, visible)).isVisible();
    }
}
