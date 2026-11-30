package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;

/**
 * Fired when mouse movement is about to rotate the player. Cancel it to keep the player's rotation (and use the
 * deltas elsewhere, for example to turn a free-look camera), or change the deltas.
 *
 * <p><b>When:</b> every frame with mouse movement, in {@code MouseHandler.turnPlayer()}, right before
 * {@code LocalPlayer.turn(dx, dy)}. The deltas already include sensitivity, smooth camera, spyglass scaling and
 * mouse inversion. {@code Entity.turn} multiplies them by 0.15 to get degrees: yaw += dx * 0.15,
 * pitch += dy * 0.15.</p>
 */
public final class MouseTurnEvent extends CancellableEvent {
    private double deltaX;
    private double deltaY;

    public MouseTurnEvent(double deltaX, double deltaY) {
        this.deltaX = deltaX;
        this.deltaY = deltaY;
    }

    /**
     * Horizontal delta (yaw), before the 0.15 degree factor.
     */
    public double getDeltaX() {
        return deltaX;
    }

    public void setDeltaX(double deltaX) {
        this.deltaX = deltaX;
    }

    /**
     * Vertical delta (pitch), before the 0.15 degree factor.
     */
    public double getDeltaY() {
        return deltaY;
    }

    public void setDeltaY(double deltaY) {
        this.deltaY = deltaY;
    }

    /**
     * Yaw change in degrees that this turn applies.
     */
    public float getYawDegrees() {
        return (float) deltaX * 0.15F;
    }

    /**
     * Pitch change in degrees that this turn applies.
     */
    public float getPitchDegrees() {
        return (float) deltaY * 0.15F;
    }
}
