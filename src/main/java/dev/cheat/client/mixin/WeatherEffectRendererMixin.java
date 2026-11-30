package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.RenderOverlayEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WeatherEffectRenderer.class)
public abstract class WeatherEffectRendererMixin {
    /**
     * Cancelled weather leaves an empty state (no columns, intensity 0), so nothing is drawn.
     */
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void cheat$onWeather(ClientLevel level, float partialTicks, Vec3 cameraPos, WeatherRenderState renderState,
                                 CallbackInfo ci) {
        if (!Client.isReady() || level.getRainLevel(partialTicks) <= 0.0F) return;
        if (Client.events().post(new RenderOverlayEvent(RenderOverlayEvent.Overlay.WEATHER)).isCancelled()) {
            renderState.reset();
            ci.cancel();
        }
    }
}
