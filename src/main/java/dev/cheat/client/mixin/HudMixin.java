package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.Render2DEvent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void cheat$onRender2D(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        // Vanilla also runs this with the HUD hidden (F1) and returns early on the loading screen.
        if (!Client.isReady() || ((Hud) (Object) this).isHidden()
                || Minecraft.getInstance().gui.screen() instanceof LevelLoadingScreen) return;
        Client.events().post(new Render2DEvent(graphics, deltaTracker));
    }
}
