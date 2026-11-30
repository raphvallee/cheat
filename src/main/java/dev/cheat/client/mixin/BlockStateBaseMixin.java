package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.BlockCollisionEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {
    /**
     * Hot (every block an entity collides with), also on the server thread: checks the listener first, then that
     * the context belongs to the local player.
     */
    @ModifyReturnValue(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"))
    private VoxelShape cheat$onCollisionShape(VoxelShape shape, @Local(argsOnly = true) BlockPos pos,
                                              @Local(argsOnly = true) CollisionContext context) {
        if (!Client.hasListeners(BlockCollisionEvent.class) || !(context instanceof EntityCollisionContext entityContext)
                || entityContext.getEntity() == null || entityContext.getEntity() != Minecraft.getInstance().player) {
            return shape;
        }
        return Client.events().post(new BlockCollisionEvent((BlockState) (Object) this, pos, shape)).getShape();
    }
}
