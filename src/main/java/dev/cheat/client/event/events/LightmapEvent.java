package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.renderer.state.LightmapRenderState;

/**
 * Lets modules change the values the lightmap is built from (Fullbright). The gamma option is clamped to 0-1 by
 * its slider; these values are not clamped.
 *
 * <p><b>When:</b> in {@code LightmapRenderStateExtractor.extract()}, after vanilla filled the state, only on
 * frames where the lightmap is rebuilt (once per client tick, while in a world). A change shows from the next
 * rebuild, at most one tick later.</p>
 *
 * <p>Write the fields of {@link #getState()} directly. Useful ones:</p>
 * <ul>
 *     <li>{@code nightVisionEffectIntensity = 1}: everything lit like with Night Vision (full bright).</li>
 *     <li>{@code brightness}: the gamma option minus the Darkness effect, above 1 brightens further.</li>
 *     <li>{@code darknessEffectScale = 0}: removes the Darkness pulsing.</li>
 *     <li>{@code ambientColor}, {@code skyFactor}, {@code blockFactor}: base light levels.</li>
 * </ul>
 */
public final class LightmapEvent extends Event {
    private final LightmapRenderState state;
    private final float partialTicks;

    public LightmapEvent(LightmapRenderState state, float partialTicks) {
        this.state = state;
        this.partialTicks = partialTicks;
    }

    public LightmapRenderState getState() {
        return state;
    }

    public float getPartialTicks() {
        return partialTicks;
    }
}
