package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;

/**
 * Fired before vanilla tilts the view because the camera entity was hurt or is dying. Cancel it to keep the view
 * straight (NoHurtCam). Cancelling removes both the hurt shake and the death roll.
 *
 * <p><b>When:</b> every frame, in {@code GameRenderer.bobHurt()}, once for the world projection
 * ({@code renderLevel}) and once for the first-person hand ({@code renderItemInHand}).
 * {@link #getHurtTime()} is the remaining hurt time in ticks, below 0 when not hurt.</p>
 */
public final class HurtCamEvent extends CancellableEvent {
    private final float hurtTime;

    public HurtCamEvent(float hurtTime) {
        this.hurtTime = hurtTime;
    }

    public float getHurtTime() {
        return hurtTime;
    }
}
