package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;
import net.minecraft.client.particle.Particle;

/**
 * Fired when a particle is about to be added to the world. Cancel it to drop the particle (NoRender).
 *
 * <p><b>When:</b> on the client thread, in {@code ParticleEngine.add()}, for every particle: from packets, block
 * breaking, entities, weather and other effects. Check the particle's class (for example
 * {@code TerrainParticle} for block breaking) to filter.</p>
 */
public final class ParticleEvent extends CancellableEvent {
    private final Particle particle;

    public ParticleEvent(Particle particle) {
        this.particle = particle;
    }

    public Particle getParticle() {
        return particle;
    }
}
