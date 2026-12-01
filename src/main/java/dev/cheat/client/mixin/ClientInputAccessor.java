package dev.cheat.client.mixin;

import net.minecraft.client.player.ClientInput;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Writes the protected movement vector of {@link ClientInput}, used by
 * {@link dev.cheat.client.event.events.MoveKeysEvent}.
 */
@Mixin(ClientInput.class)
public interface ClientInputAccessor {
    @Accessor("moveVector")
    void setMoveVector(Vec2 moveVector);
}
