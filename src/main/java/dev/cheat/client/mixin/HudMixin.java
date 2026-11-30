package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.HudElementEvent;
import dev.cheat.client.event.events.Render2DEvent;
import dev.cheat.client.event.events.RenderOverlayEvent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Shadow
    @Final
    private static Identifier POWDER_SNOW_OUTLINE_LOCATION;

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void cheat$onRender2D(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        // Vanilla also runs this with the HUD hidden (F1) and returns early on the loading screen.
        if (!Client.isReady() || ((Hud) (Object) this).isHidden()
                || Minecraft.getInstance().gui.screen() instanceof LevelLoadingScreen) return;
        Client.events().post(new Render2DEvent(graphics, deltaTracker));
    }

    // ---------------------------------------------------------------- HUD elements (HudElementEvent)

    @Unique
    private static void cheat$element(HudElementEvent.Element element, GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (Client.isReady() && Client.events().post(new HudElementEvent(element, graphics)).isCancelled()) ci.cancel();
    }

    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    private void cheat$onCrosshair(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        cheat$element(HudElementEvent.Element.CROSSHAIR, graphics, ci);
    }

    @Inject(method = "extractEffects", at = @At("HEAD"), cancellable = true)
    private void cheat$onEffects(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        cheat$element(HudElementEvent.Element.STATUS_EFFECTS, graphics, ci);
    }

    @Inject(method = "extractBossOverlay", at = @At("HEAD"), cancellable = true)
    private void cheat$onBossBar(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        cheat$element(HudElementEvent.Element.BOSS_BAR, graphics, ci);
    }

    @Inject(method = "extractScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void cheat$onScoreboard(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        cheat$element(HudElementEvent.Element.SCOREBOARD, graphics, ci);
    }

    @Inject(method = "extractOverlayMessage", at = @At("HEAD"), cancellable = true)
    private void cheat$onActionBar(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        cheat$element(HudElementEvent.Element.ACTION_BAR, graphics, ci);
    }

    @Inject(method = "extractTitle", at = @At("HEAD"), cancellable = true)
    private void cheat$onTitle(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        cheat$element(HudElementEvent.Element.TITLE, graphics, ci);
    }

    @Inject(method = "extractTabList", at = @At("HEAD"), cancellable = true)
    private void cheat$onTabList(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        cheat$element(HudElementEvent.Element.TAB_LIST, graphics, ci);
    }

    // ---------------------------------------------------------------- camera overlays (RenderOverlayEvent)

    @Unique
    private static void cheat$overlay(RenderOverlayEvent.Overlay overlay, CallbackInfo ci) {
        if (Client.isReady() && Client.events().post(new RenderOverlayEvent(overlay)).isCancelled()) ci.cancel();
    }

    @Inject(method = "extractVignette", at = @At("HEAD"), cancellable = true)
    private void cheat$onVignette(CallbackInfo ci) {
        cheat$overlay(RenderOverlayEvent.Overlay.VIGNETTE, ci);
    }

    @Inject(method = "extractSpyglassOverlay", at = @At("HEAD"), cancellable = true)
    private void cheat$onSpyglass(CallbackInfo ci) {
        cheat$overlay(RenderOverlayEvent.Overlay.SPYGLASS, ci);
    }

    /**
     * Used for the worn item camera overlay (carved pumpkin) and the powder snow outline.
     */
    @Inject(method = "extractTextureOverlay", at = @At("HEAD"), cancellable = true)
    private void cheat$onTextureOverlay(GuiGraphicsExtractor graphics, Identifier texture, float alpha, CallbackInfo ci) {
        cheat$overlay(texture.equals(POWDER_SNOW_OUTLINE_LOCATION)
                ? RenderOverlayEvent.Overlay.POWDER_SNOW : RenderOverlayEvent.Overlay.HELMET, ci);
    }

    @Inject(method = "extractPortalOverlay", at = @At("HEAD"), cancellable = true)
    private void cheat$onPortal(CallbackInfo ci) {
        cheat$overlay(RenderOverlayEvent.Overlay.PORTAL, ci);
    }

    @Inject(method = "extractConfusionOverlay", at = @At("HEAD"), cancellable = true)
    private void cheat$onNausea(CallbackInfo ci) {
        cheat$overlay(RenderOverlayEvent.Overlay.NAUSEA, ci);
    }
}
