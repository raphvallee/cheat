package dev.cheat.client.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Click delays and click actions of {@link Minecraft}, see {@link dev.cheat.client.event.events.ClickEvent}.
 */
@Mixin(Minecraft.class)
public interface MinecraftAccessor {
    /**
     * Ticks before an attack click works again. Set to 10 after a miss in survival, 10000 while a screen is open.
     */
    @Accessor("missTime")
    int getMissTime();

    @Accessor("missTime")
    void setMissTime(int missTime);

    /**
     * Ticks before holding the use key uses again (4 after each use). Set to 0 for FastPlace.
     */
    @Accessor("rightClickDelay")
    int getRightClickDelay();

    @Accessor("rightClickDelay")
    void setRightClickDelay(int rightClickDelay);

    /**
     * One attack click on the crosshair target. Returns whether the targeted block broke at once.
     */
    @Invoker("startAttack")
    boolean invokeStartAttack();

    /**
     * Continues (or with {@code false}, stops) breaking the crosshair block.
     */
    @Invoker("continueAttack")
    void invokeContinueAttack(boolean down);

    /**
     * One use click on the crosshair target or with the held item.
     */
    @Invoker("startUseItem")
    void invokeStartUseItem();
}
