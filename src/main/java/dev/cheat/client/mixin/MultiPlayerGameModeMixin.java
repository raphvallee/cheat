package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.AttackEvent;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Attack, interaction and block breaking hooks.
 */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    // ---------------------------------------------------------------- attack (AttackEvent)

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void cheat$onAttackPre(Player player, Entity entity, CallbackInfo ci) {
        if (Client.isReady() && Client.events().post(new AttackEvent(AttackEvent.State.PRE, player, entity)).isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "attack", at = @At("RETURN"))
    private void cheat$onAttackPost(Player player, Entity entity, CallbackInfo ci) {
        if (Client.isReady()) Client.events().post(new AttackEvent(AttackEvent.State.POST, player, entity));
    }
}
