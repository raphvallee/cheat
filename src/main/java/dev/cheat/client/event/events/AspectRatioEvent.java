package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;

/**
 * Lets modules stretch or squash the 3D view (Aspect: stretched resolution).
 *
 * <p><b>When:</b> every frame on the render thread, when the perspective projection is set up:</p>
 * <ul>
 *     <li>{@link Target#WORLD}: in {@code Camera.update()}, for the world.</li>
 *     <li>{@link Target#HAND}: in {@code GameRenderer.render3dHud()}, for the first-person hands.</li>
 * </ul>
 *
 * <p>{@link #getRatio()} starts as width / height of the window. A smaller ratio stretches the image horizontally.
 * Frustum culling keeps the window's ratio, so a ratio larger than the window can show chunks and entities popping
 * in at the screen edges.</p>
 */
public final class AspectRatioEvent extends Event {
    private final Target target;
    private float ratio;

    public AspectRatioEvent(Target target, float ratio) {
        this.target = target;
        this.ratio = ratio;
    }

    public Target getTarget() {
        return target;
    }

    public float getRatio() {
        return ratio;
    }

    public void setRatio(float ratio) {
        this.ratio = ratio;
    }

    public enum Target {WORLD, HAND}
}
