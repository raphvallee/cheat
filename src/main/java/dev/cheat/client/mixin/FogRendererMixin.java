package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.FogEnvironmentEvent;
import dev.cheat.client.event.events.FogEvent;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import net.minecraft.client.renderer.fog.environment.BlindnessFogEnvironment;
import net.minecraft.client.renderer.fog.environment.DarknessFogEnvironment;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.renderer.fog.environment.LavaFogEnvironment;
import net.minecraft.client.renderer.fog.environment.PowderedSnowFogEnvironment;
import net.minecraft.client.renderer.fog.environment.WaterFogEnvironment;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Unique
    private static FogEnvironmentEvent.Kind cheat$kind(FogEnvironment environment) {
        if (environment instanceof LavaFogEnvironment) return FogEnvironmentEvent.Kind.LAVA;
        if (environment instanceof PowderedSnowFogEnvironment) return FogEnvironmentEvent.Kind.POWDER_SNOW;
        if (environment instanceof BlindnessFogEnvironment) return FogEnvironmentEvent.Kind.BLINDNESS;
        if (environment instanceof DarknessFogEnvironment) return FogEnvironmentEvent.Kind.DARKNESS;
        if (environment instanceof WaterFogEnvironment) return FogEnvironmentEvent.Kind.WATER;
        return null;
    }

    /**
     * Both loops over the environments: the color source in {@code computeFogColor} and the distances in
     * {@code setupFog}. Vanilla throws when no environment provides a color, so the atmospheric fog (last in the
     * list) becomes the fallback when the others were turned off.
     */
    @WrapOperation(method = {"computeFogColor", "setupFog"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/fog/environment/FogEnvironment;isApplicable(Lnet/minecraft/world/level/material/FogType;Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean cheat$onFogEnvironment(FogEnvironment environment, FogType fogType, Entity entity,
                                           Operation<Boolean> original,
                                           @Share("colorSource") LocalBooleanRef colorSource) {
        boolean applicable = original.call(environment, fogType, entity);
        if (Client.hasListeners(FogEnvironmentEvent.class)) {
            FogEnvironmentEvent.Kind kind = cheat$kind(environment);
            if (kind != null) {
                applicable = Client.events().post(new FogEnvironmentEvent(kind, environment, applicable)).isApplicable();
            } else if (environment instanceof AtmosphericFogEnvironment && !colorSource.get()) {
                applicable = true;
            }
        }
        if (applicable && environment.providesColor()) colorSource.set(true);
        return applicable;
    }

    @ModifyReturnValue(method = "setupFog", at = @At("RETURN"))
    private FogData cheat$onFog(FogData fog, @Local(argsOnly = true) Camera camera) {
        if (Client.isReady()) Client.events().post(new FogEvent(camera, camera.getFluidInCamera(), fog));
        return fog;
    }
}
