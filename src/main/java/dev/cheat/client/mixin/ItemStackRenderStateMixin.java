package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.ItemModelSubmitEvent;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ItemStackRenderState.class)
public abstract class ItemStackRenderStateMixin {
    @Shadow
    ItemDisplayContext displayContext;

    /**
     * Hot: every item drawn, in the world and in the GUI.
     */
    @WrapMethod(method = "submit")
    private void cheat$onSubmit(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay,
                                int outlineColor, Operation<Void> original) {
        if (!Client.hasListeners(ItemModelSubmitEvent.class)) {
            original.call(poseStack, collector, light, overlay, outlineColor);
            return;
        }
        ItemModelSubmitEvent event = Client.events().post(new ItemModelSubmitEvent((ItemStackRenderState) (Object) this,
                displayContext, poseStack, collector, light, overlay, outlineColor));
        if (!event.isCancelled()) {
            original.call(poseStack, collector, event.getLight(), event.getOverlay(), event.getOutlineColor());
        }
    }
}
