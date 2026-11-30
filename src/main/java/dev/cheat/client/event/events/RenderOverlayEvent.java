package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;

/**
 * Fired before vanilla draws a screen overlay or a view effect. Cancel it to hide that overlay (NoRender).
 *
 * <p><b>When:</b> every frame the overlay would be drawn, right before it is drawn. {@link #getOverlay()} says which
 * one and where it is hooked:</p>
 * <ul>
 *     <li>{@link Overlay#BLOCK}: the block texture shown when the camera is inside a block
 *     ({@code ScreenEffectRenderer.submitBlockSprite}).</li>
 *     <li>{@link Overlay#WATER}: the underwater texture ({@code ScreenEffectRenderer.submitWater}).</li>
 *     <li>{@link Overlay#FIRE}: the first-person fire ({@code ScreenEffectRenderer.submitFire}).</li>
 *     <li>{@link Overlay#TOTEM}: the item activation animation, e.g. the totem of undying
 *     ({@code ScreenEffectRenderer.renderItemActivationAnimation}).</li>
 *     <li>{@link Overlay#VIGNETTE}: the darkened screen edges ({@code Hud.extractVignette}).</li>
 *     <li>{@link Overlay#SPYGLASS}: the spyglass scope ({@code Hud.extractSpyglassOverlay}). The zoom stays.</li>
 *     <li>{@link Overlay#HELMET}: the camera overlay of a worn item, e.g. the carved pumpkin
 *     ({@code Hud.extractTextureOverlay}).</li>
 *     <li>{@link Overlay#POWDER_SNOW}: the frozen outline in powder snow ({@code Hud.extractTextureOverlay}).</li>
 *     <li>{@link Overlay#PORTAL}: the nether portal swirl ({@code Hud.extractPortalOverlay}).</li>
 *     <li>{@link Overlay#NAUSEA}: the nausea tint ({@code Hud.extractConfusionOverlay}). The view wobble is done by
 *     the post effect and is not affected.</li>
 *     <li>{@link Overlay#WEATHER}: rain and snow ({@code WeatherEffectRenderer.extractRenderState}, once per frame
 *     while it rains). Rain splash particles and sounds are not affected; use {@link ParticleEvent} for the
 *     particles.</li>
 * </ul>
 *
 * @see ParticleEvent
 * @see HurtCamEvent
 * @see HudElementEvent
 */
public final class RenderOverlayEvent extends CancellableEvent {
    private final Overlay overlay;

    public RenderOverlayEvent(Overlay overlay) {
        this.overlay = overlay;
    }

    public Overlay getOverlay() {
        return overlay;
    }

    public enum Overlay {BLOCK, WATER, FIRE, TOTEM, VIGNETTE, SPYGLASS, HELMET, POWDER_SNOW, PORTAL, NAUSEA, WEATHER}
}
