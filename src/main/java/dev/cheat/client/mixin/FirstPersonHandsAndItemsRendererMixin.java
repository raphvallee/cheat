package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.HeldItemRenderEvent;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {
    /**
     * Wraps each hand. The extra push/pop keeps the event's transforms on this hand only.
     */
    @WrapOperation(method = "submitHandsWithItems", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;submitArmWithItem(Lnet/minecraft/client/renderer/state/level/PlayerRenderState;Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"))
    private void cheat$onArm(FirstPersonHandsAndItemsRenderer renderer, PlayerRenderState playerState,
                             FirstPersonHandsAndItemsRenderState state, float partialTicks, float xRot,
                             InteractionHand hand, float attack, ItemStack item, float inverseArmHeight,
                             PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
                             Operation<Void> original) {
        if (!Client.hasListeners(HeldItemRenderEvent.class)) {
            original.call(renderer, playerState, state, partialTicks, xRot, hand, attack, item, inverseArmHeight,
                    poseStack, collector, lightCoords);
            return;
        }
        poseStack.pushPose();
        HeldItemRenderEvent event = Client.events().post(new HeldItemRenderEvent(HeldItemRenderEvent.Phase.ARM,
                hand, item, poseStack, attack, inverseArmHeight));
        if (!event.isCancelled()) {
            original.call(renderer, playerState, state, partialTicks, xRot, hand, event.getSwingProgress(), item,
                    event.getEquipProgress(), poseStack, collector, lightCoords);
        }
        poseStack.popPose();
    }

    @WrapOperation(method = "submitArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private void cheat$onItem(ItemStackRenderState itemState, PoseStack poseStack, SubmitNodeCollector collector,
                              int lightCoords, int overlayCoords, int outlineColor, Operation<Void> original,
                              @Local(argsOnly = true) InteractionHand hand, @Local(argsOnly = true) ItemStack item,
                              @Local(argsOnly = true, ordinal = 2) float attack,
                              @Local(argsOnly = true, ordinal = 3) float inverseArmHeight) {
        if (Client.hasListeners(HeldItemRenderEvent.class) && Client.events().post(new HeldItemRenderEvent(
                HeldItemRenderEvent.Phase.ITEM, hand, item, poseStack, attack, inverseArmHeight)).isCancelled()) {
            return;
        }
        original.call(itemState, poseStack, collector, lightCoords, overlayCoords, outlineColor);
    }
}
