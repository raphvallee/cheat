package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.RiptideEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TridentItem.class)
public abstract class TridentItemMixin {
    /**
     * Also runs on the server in singleplayer: only the local player fires the event.
     */
    @WrapOperation(method = "releaseUsing", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;push(DDD)V"))
    private void cheat$onRiptide(Player player, double x, double y, double z, Operation<Void> original) {
        if (Client.isReady() && player instanceof LocalPlayer local && local == Minecraft.getInstance().player) {
            Vec3 push = Client.events().post(new RiptideEvent(local, new Vec3(x, y, z))).getPush();
            x = push.x;
            y = push.y;
            z = push.z;
        }
        original.call(player, x, y, z);
    }
}
