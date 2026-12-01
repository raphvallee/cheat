package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.MountSaddleEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mob.class)
public abstract class MobMixin {
    /**
     * Called for every mob, also on the server thread and while rendering: only a mob ridden by the local player
     * fires the event.
     */
    @ModifyReturnValue(method = "isSaddled", at = @At("RETURN"))
    private boolean cheat$onSaddled(boolean saddled) {
        Mob self = (Mob) (Object) this;
        if (!Client.hasListeners(MountSaddleEvent.class) || self.getFirstPassenger() == null
                || self.getFirstPassenger() != Minecraft.getInstance().player) {
            return saddled;
        }
        return Client.events().post(new MountSaddleEvent(self, saddled)).isSaddled();
    }
}
