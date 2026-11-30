package dev.cheat.client.event.events;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cheat.client.event.CancellableEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * Lets modules move, scale and animate the first-person hands and held items (Animations, ViewModel).
 *
 * <p><b>When:</b> every frame in first person, in {@code FirstPersonHandsAndItemsRenderer} (render thread), once per
 * drawn hand and phase:</p>
 * <ul>
 *     <li>{@link Phase#ARM}: before vanilla draws one arm with its item ({@code submitArmWithItem}). Transforms on
 *     {@link #getPoseStack()} move the arm and the item and apply to this hand only. The swing and equip progress
 *     can be changed. Cancel to hide the hand and its item.</li>
 *     <li>{@link Phase#ITEM}: right before the item model is drawn, after vanilla's hand, swing and use
 *     transforms. Transforms move the item only. Cancel to hide the item. Not fired for empty hands and maps.</li>
 * </ul>
 */
public final class HeldItemRenderEvent extends CancellableEvent {
    private final Phase phase;
    private final InteractionHand hand;
    private final ItemStack item;
    private final PoseStack poseStack;
    private float swingProgress;
    private float equipProgress;

    public HeldItemRenderEvent(Phase phase, InteractionHand hand, ItemStack item, PoseStack poseStack,
                               float swingProgress, float equipProgress) {
        this.phase = phase;
        this.hand = hand;
        this.item = item;
        this.poseStack = poseStack;
        this.swingProgress = swingProgress;
        this.equipProgress = equipProgress;
    }

    public Phase getPhase() {
        return phase;
    }

    public InteractionHand getHand() {
        return hand;
    }

    public ItemStack getItem() {
        return item;
    }

    public PoseStack getPoseStack() {
        return poseStack;
    }

    /**
     * Swing (attack) animation progress, 0 to 1. 0 for the hand that is not swinging. Writable in
     * {@link Phase#ARM}.
     */
    public float getSwingProgress() {
        return swingProgress;
    }

    public void setSwingProgress(float swingProgress) {
        this.swingProgress = swingProgress;
    }

    /**
     * How far the hand is lowered: 0 = fully raised, 1 = out of view (item switch and attack cooldown). Writable in
     * {@link Phase#ARM}.
     */
    public float getEquipProgress() {
        return equipProgress;
    }

    public void setEquipProgress(float equipProgress) {
        this.equipProgress = equipProgress;
    }

    public enum Phase {ARM, ITEM}
}
