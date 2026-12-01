package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * Lets modules hide or fake a status effect on the player, for everything the client computes from it
 * (AntiLevitation, PotionSpoof, AntiBlind against blindness, darkness and nausea).
 *
 * <p><b>When:</b> on the client thread, every call of {@code LivingEntity.hasEffect(effect)} or
 * {@code getEffect(effect)} on the local player. Hot (movement, rendering, fog and the HUD read effects many times
 * per tick and frame). Only built while a handler is subscribed. {@link #getInstance()} starts as the active
 * effect, {@code null} when the player does not have it.</p>
 *
 * <p>Set {@code null} to hide the effect (levitation stops lifting in {@code travel}, the blindness and darkness fog
 * environments stop applying, jump boost and haste stop counting), or an instance to fake one. Code that reads
 * {@code getActiveEffects()} / {@code getActiveEffectsMap()} directly (the HUD effect icons, the inventory list)
 * still sees the real effects. The server applies the real effects to its own simulation.</p>
 */
public final class EffectEvent extends Event {
    private final LocalPlayer player;
    private final Holder<MobEffect> effect;
    private MobEffectInstance instance;

    public EffectEvent(LocalPlayer player, Holder<MobEffect> effect, MobEffectInstance instance) {
        this.player = player;
        this.effect = effect;
        this.instance = instance;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    /**
     * Compare with the constants in {@code MobEffects}, for example {@code effect.is(MobEffects.LEVITATION)}.
     */
    public Holder<MobEffect> getEffect() {
        return effect;
    }

    public MobEffectInstance getInstance() {
        return instance;
    }

    public void setInstance(MobEffectInstance instance) {
        this.instance = instance;
    }
}
