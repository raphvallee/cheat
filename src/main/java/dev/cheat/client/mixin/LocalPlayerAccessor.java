package dev.cheat.client.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Private {@link LocalPlayer} methods used by {@link dev.cheat.client.event.events.MoveInputEvent}.
 */
@Mixin(LocalPlayer.class)
public interface LocalPlayerAccessor {
    @Invoker("itemUseSpeedMultiplier")
    float invokeItemUseSpeedMultiplier();

    @Invoker("modifyInputSpeedForSquareMovement")
    static Vec2 invokeModifyInputSpeedForSquareMovement(Vec2 input) {
        throw new AssertionError("replaced by Mixin");
    }
}
