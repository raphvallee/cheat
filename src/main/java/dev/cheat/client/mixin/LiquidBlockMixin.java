package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.FluidCollisionEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LiquidBlock.class)
public abstract class LiquidBlockMixin {
    /**
     * Also called for every other entity, on the server thread too in singleplayer: only the local player's
     * collision context fires the event.
     */
    @ModifyReturnValue(method = "getCollisionShape", at = @At("RETURN"))
    private VoxelShape cheat$onFluidCollision(VoxelShape shape, @Local(argsOnly = true) BlockState state,
                                              @Local(argsOnly = true) BlockPos pos,
                                              @Local(argsOnly = true) CollisionContext context) {
        if (!Client.isReady() || !(context instanceof EntityCollisionContext entityContext)
                || entityContext.getEntity() == null || entityContext.getEntity() != Minecraft.getInstance().player) {
            return shape;
        }
        return Client.events().post(new FluidCollisionEvent(state, pos, shape)).getShape();
    }
}
