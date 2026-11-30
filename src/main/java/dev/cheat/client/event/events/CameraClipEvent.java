package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;

/**
 * Lets modules change the third-person camera distance and whether blocks push the camera closer
 * (CameraClip / ViewClip).
 *
 * <p><b>When:</b> every frame in third person (back or front view), in {@code Camera.alignWithEntity()}, where
 * vanilla calls {@code getMaxZoom(distance)}. {@link #getDistance()} starts as vanilla's distance (the
 * {@code camera_distance} attribute times the entity scale, 4 blocks by default). With {@link #isClip()} true,
 * vanilla then shortens the distance when a block is in the way; with it false the camera goes through blocks.</p>
 */
public final class CameraClipEvent extends Event {
    private float distance;
    private boolean clip = true;

    public CameraClipEvent(float distance) {
        this.distance = distance;
    }

    public float getDistance() {
        return distance;
    }

    public void setDistance(float distance) {
        this.distance = distance;
    }

    /**
     * Whether blocks between the player and the camera move the camera closer. {@code true} by default.
     */
    public boolean isClip() {
        return clip;
    }

    public void setClip(boolean clip) {
        this.clip = clip;
    }
}
