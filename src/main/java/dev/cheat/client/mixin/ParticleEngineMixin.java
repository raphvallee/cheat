package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.ParticleEvent;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void cheat$onParticle(Particle particle, CallbackInfo ci) {
        if (Client.hasListeners(ParticleEvent.class) && Client.events().post(new ParticleEvent(particle)).isCancelled()) {
            ci.cancel();
        }
    }
}
