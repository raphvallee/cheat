package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.SkinEvent;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerInfo.class)
public abstract class PlayerInfoMixin {
    @ModifyReturnValue(method = "getSkin", at = @At("RETURN"))
    private PlayerSkin cheat$onSkin(PlayerSkin skin) {
        if (!Client.hasListeners(SkinEvent.class)) return skin;
        return Client.events().post(new SkinEvent(((PlayerInfo) (Object) this).getProfile(), skin)).getSkin();
    }
}
