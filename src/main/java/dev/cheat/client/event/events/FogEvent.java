package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.world.level.material.FogType;

/**
 * Lets modules change the fog distances and color (AntiBlind, CustomAmbience, NoFog).
 *
 * <p><b>When:</b> once per frame on the render thread, at the end of {@code FogRenderer.setupFog()}, after the
 * active fog environment ({@link FogEnvironmentEvent}) set the environment distances and the render distance fog was
 * added. Vanilla writes {@link #getFog()} to the fog uniform right after.</p>
 *
 * <p>{@link FogData} fields (blocks from the camera): {@code environmentalStart} / {@code environmentalEnd} (water,
 * lava, blindness, weather), {@code renderDistanceStart} / {@code renderDistanceEnd} (edge of the loaded world),
 * {@code skyEnd}, {@code cloudEnd}, and {@code color} (RGBA, 0 to 1). Set an end to {@code Float.MAX_VALUE} to
 * remove that fog. {@code FogRenderer.toggleFog()} (F3+F) skips fog completely.</p>
 */
public final class FogEvent extends Event {
    private final Camera camera;
    private final FogType fogType;
    private final FogData fog;

    public FogEvent(Camera camera, FogType fogType, FogData fog) {
        this.camera = camera;
        this.fogType = fogType;
        this.fog = fog;
    }

    public Camera getCamera() {
        return camera;
    }

    /**
     * The fluid or block the camera is in: {@code WATER}, {@code LAVA}, {@code POWDER_SNOW}, or {@code NONE}.
     */
    public FogType getFogType() {
        return fogType;
    }

    /**
     * The fog for this frame; change its fields directly.
     */
    public FogData getFog() {
        return fog;
    }
}
