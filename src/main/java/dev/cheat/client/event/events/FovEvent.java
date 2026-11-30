package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;

/**
 * Lets modules change the field of view, without the 30-110 clamp of the options slider (Zoom, CustomFOV).
 *
 * <p><b>When:</b> every frame in a world, in {@code Camera.update()}. In 26.3 the FOV is computed by
 * {@code Camera.calculateFov} / {@code calculateHudFov}; {@code GameRenderer} only reads {@code Camera.getFov()}.</p>
 * <ul>
 *     <li>{@link Kind#WORLD}: the world FOV in degrees, after the options value, the speed/effect modifier, death
 *     and the underwater/lava change.</li>
 *     <li>{@link Kind#HAND}: the FOV the first-person hand and held item are drawn with (70 plus the same death and
 *     fluid changes).</li>
 * </ul>
 * <p>Keep the value between about 1 and 179: the projection breaks outside of it.</p>
 */
public final class FovEvent extends Event {
    private final Kind kind;
    private float fov;

    public FovEvent(Kind kind, float fov) {
        this.kind = kind;
        this.fov = fov;
    }

    public Kind getKind() {
        return kind;
    }

    public float getFov() {
        return fov;
    }

    public void setFov(float fov) {
        this.fov = fov;
    }

    public enum Kind {WORLD, HAND}
}
