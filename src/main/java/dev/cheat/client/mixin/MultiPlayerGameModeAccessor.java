package dev.cheat.client.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Block breaking state of {@link MultiPlayerGameMode}, see {@link dev.cheat.client.event.events.BlockBreakEvent}.
 */
@Mixin(MultiPlayerGameMode.class)
public interface MultiPlayerGameModeAccessor {
    /**
     * Progress of the block being broken, 0 to 1. It breaks once the progress reaches 1.
     */
    @Accessor("destroyProgress")
    float getDestroyProgress();

    @Accessor("destroyProgress")
    void setDestroyProgress(float destroyProgress);

    /**
     * Ticks to wait before the next block starts breaking (5 after each break and each creative hit).
     */
    @Accessor("destroyDelay")
    int getDestroyDelay();

    @Accessor("destroyDelay")
    void setDestroyDelay(int destroyDelay);

    /**
     * The block being broken. Only meaningful while {@code isDestroying()}.
     */
    @Accessor("destroyBlockPos")
    BlockPos getDestroyBlockPos();
}
