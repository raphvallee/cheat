package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.AttackSlowdownEvent;
import dev.cheat.client.event.events.EdgeBackOffEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class PlayerMixin {
    /**
     * The local player, or {@code null} for other players (also server players in singleplayer).
     */
    @Unique
    private LocalPlayer cheat$localPlayer() {
        return Client.isReady() && (Object) this instanceof LocalPlayer player
                && player == Minecraft.getInstance().player ? player : null;
    }

    @ModifyExpressionValue(method = "maybeBackOffFromEdge", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;isStayingOnGroundSurface()Z"))
    private boolean cheat$onEdgeBackOff(boolean sneaking) {
        LocalPlayer player = cheat$localPlayer();
        if (player == null) return sneaking;
        return Client.events().post(new EdgeBackOffEvent(player, sneaking)).isBackOff();
    }

    /*
     * Attack slowdown: the event is posted at the motion change and shared with the sprint stop right after it.
     */
    @WrapOperation(method = "causeExtraKnockback", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private void cheat$onAttackSlowdown(Player self, Vec3 motion, Operation<Void> original,
                                        @Local(argsOnly = true) Entity target,
                                        @Share("attackSlowdown") LocalRef<AttackSlowdownEvent> shared) {
        LocalPlayer player = cheat$localPlayer();
        if (player != null) shared.set(Client.events().post(new AttackSlowdownEvent(player, target)));
        if (shared.get() == null || shared.get().isSlowdown()) original.call(self, motion);
    }

    @WrapOperation(method = "causeExtraKnockback", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;setSprinting(Z)V"))
    private void cheat$onAttackStopSprint(Player self, boolean sprinting, Operation<Void> original,
                                          @Share("attackSlowdown") LocalRef<AttackSlowdownEvent> shared) {
        if (shared.get() == null || shared.get().isStopSprint()) original.call(self, sprinting);
    }
}
