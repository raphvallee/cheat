package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.CameraType;

/**
 * Lets modules override the camera perspective without changing the F5 setting (AutoF5, QuickPerspectiveSwap,
 * FreeCam, FreeLook).
 *
 * <p><b>When:</b> every call of {@code Options.getCameraType()}, on the client thread: every frame (camera setup,
 * hand and player rendering, crosshair) and in several per-tick checks. Only built while a handler is subscribed.
 * {@link #getType()} starts as the setting.</p>
 *
 * <p>The F5 key cycles from the value returned here ({@code setCameraType(getCameraType().cycle())}), so pressing
 * it while overriding stores the next perspective after the override. Vanilla only reruns the entity post effect
 * check (spectating a creeper or spider) on F5.</p>
 */
public final class PerspectiveEvent extends Event {
    private CameraType type;

    public PerspectiveEvent(CameraType type) {
        this.type = type;
    }

    /**
     * {@code FIRST_PERSON}, {@code THIRD_PERSON_BACK} or {@code THIRD_PERSON_FRONT}.
     */
    public CameraType getType() {
        return type;
    }

    public void setType(CameraType type) {
        this.type = type;
    }
}
