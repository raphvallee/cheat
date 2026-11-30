package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.LightmapEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin {
    /**
     * {@code needsUpdate} is copied into the state at the start, and only filled frames (true) are uploaded.
     */
    @Inject(method = "extract", at = @At("RETURN"))
    private void cheat$onLightmap(LightmapRenderState renderState, float partialTicks, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (renderState.needsUpdate && Client.isReady() && mc.level != null && mc.player != null) {
            Client.events().post(new LightmapEvent(renderState, partialTicks));
        }
    }
}
