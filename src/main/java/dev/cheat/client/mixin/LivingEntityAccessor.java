package dev.cheat.client.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Jump delay of {@link LivingEntity}, see {@link dev.cheat.client.event.events.JumpEvent}.
 */
@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    /**
     * Ticks before holding the jump key jumps again. Set to 10 on each jump, to 0 when the key is released. Set
     * to 0 every tick for NoJumpDelay.
     */
    @Accessor("noJumpDelay")
    int getNoJumpDelay();

    @Accessor("noJumpDelay")
    void setNoJumpDelay(int noJumpDelay);
}
