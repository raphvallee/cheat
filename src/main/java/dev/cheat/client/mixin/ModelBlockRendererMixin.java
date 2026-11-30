package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.BlockFaceCullEvent;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererMixin {
    @Inject(method = "shouldRenderFace", at = @At("RETURN"), cancellable = true)
    private void cheat$onFaceCull(BlockAndTintGetter level, BlockState state, Direction direction, BlockPos neighborPos,
                                  CallbackInfoReturnable<Boolean> cir) {
        if (!Client.hasListeners(BlockFaceCullEvent.class)) return;
        BlockFaceCullEvent event = Client.events().post(new BlockFaceCullEvent(state, level.getBlockState(neighborPos),
                direction, neighborPos, cir.getReturnValueZ()));
        cir.setReturnValue(event.isDraw());
    }
}
