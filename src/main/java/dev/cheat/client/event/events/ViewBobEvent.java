package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;

/**
 * Lets modules remove or scale the view bobbing while walking (NoBob, DankBobbing, steady Tracers).
 *
 * <p><b>When:</b> every frame on the render thread, in {@code GameRenderer}, right before vanilla's
 * {@code bobView()}, only with the "View Bobbing" option on:</p>
 * <ul>
 *     <li>{@link Target#WORLD}: in {@code renderLevel()}, applied to the world projection. Lines drawn in the world
 *     (Tracers) move with it.</li>
 *     <li>{@link Target#HAND}: in {@code renderItemInHand()}, applied to the first-person hands.</li>
 * </ul>
 *
 * <p>Cancel to skip the bobbing. {@link #getBob()} is the amplitude ({@code CameraEntityRenderState.bob}, from the
 * walking speed); vanilla only bobs for players. {@link HurtCamEvent} covers the hurt shake.</p>
 */
public final class ViewBobEvent extends CancellableEvent {
    private final Target target;
    private float bob;

    public ViewBobEvent(Target target, float bob) {
        this.target = target;
        this.bob = bob;
    }

    public Target getTarget() {
        return target;
    }

    public float getBob() {
        return bob;
    }

    public void setBob(float bob) {
        this.bob = bob;
    }

    public enum Target {WORLD, HAND}
}
