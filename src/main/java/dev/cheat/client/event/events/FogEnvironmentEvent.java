package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;

/**
 * Lets modules turn off a fog environment: the blindness, darkness, water, lava and powder snow fogs (AntiBlind,
 * CustomAmbience).
 *
 * <p><b>When:</b> on the render thread, twice per frame per environment that vanilla checks, in
 * {@code FogRenderer.computeFogColor()} and {@code setupFog()}, for each {@code isApplicable()} call. Only built
 * while a handler is subscribed. Vanilla checks the environments in this order and uses the first applicable one
 * for the distances: lava, powder snow, blindness, darkness, water, atmospheric.</p>
 *
 * <p>Set {@link #setApplicable(boolean)} to {@code false} to skip the environment; the next applicable one is used,
 * and the normal atmospheric fog takes over when none is left (also under water). Blindness and darkness also
 * darken the fog color; skipping them removes that too. The darkness effect's pulsing light is in
 * {@link LightmapEvent}; the effect itself can be hidden with {@link EffectEvent}.</p>
 */
public final class FogEnvironmentEvent extends Event {
    private final Kind kind;
    private final FogEnvironment environment;
    private boolean applicable;

    public FogEnvironmentEvent(Kind kind, FogEnvironment environment, boolean applicable) {
        this.kind = kind;
        this.environment = environment;
        this.applicable = applicable;
    }

    public Kind getKind() {
        return kind;
    }

    public FogEnvironment getEnvironment() {
        return environment;
    }

    public boolean isApplicable() {
        return applicable;
    }

    public void setApplicable(boolean applicable) {
        this.applicable = applicable;
    }

    public enum Kind {LAVA, POWDER_SNOW, BLINDNESS, DARKNESS, WATER}
}
