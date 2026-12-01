package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.BlockOutlineEvent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Shadow
    @Final
    private GameRenderer gameRenderer;

    @Inject(method = "submitBlockOutline", at = @At("HEAD"), cancellable = true)
    private void cheat$onOutline(PoseStack poseStack, SubmitNodeCollector collector, LevelRenderState levelState,
                                 CallbackInfo ci, @Share("outline") LocalRef<BlockOutlineEvent> shared) {
        BlockOutlineRenderState state = levelState.blockOutlineRenderState;
        if (!Client.isReady() || state == null) return;
        int color = state.highContrast() ? 0xFF57FFE1 : 0x66000000;
        float width = gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;
        BlockOutlineEvent event = Client.events().post(new BlockOutlineEvent(state.pos(), state.shape(), color, width));
        if (event.isCancelled()) ci.cancel();
        else shared.set(event);
    }

    /**
     * The second {@code submitHitOutline} call is the main outline; the first is the black high contrast underlay.
     */
    @WrapOperation(method = "submitBlockOutline", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;submitHitOutline(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/state/level/BlockOutlineRenderState;IFZ)V",
            ordinal = 1))
    private void cheat$onOutlineColor(LevelRenderer self, PoseStack poseStack, SubmitNodeCollector collector,
                                      RenderType renderType, BlockOutlineRenderState state, int color, float width,
                                      boolean afterTerrain, Operation<Void> original,
                                      @Share("outline") LocalRef<BlockOutlineEvent> shared) {
        BlockOutlineEvent event = shared.get();
        if (event != null) {
            color = event.getColor();
            width = event.getWidth();
        }
        original.call(self, poseStack, collector, renderType, state, color, width, afterTerrain);
    }
}
