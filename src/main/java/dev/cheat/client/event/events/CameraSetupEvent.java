package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Lets modules give the camera a rotation and position different from the camera entity's, without changing the
 * entity (FreeLook, rotation preview).
 *
 * <p><b>When:</b> every frame in a world, in {@code Camera.alignWithEntity()} (from {@code Camera.update}), after
 * the camera copied the entity's interpolated view rotation and eye position and before the third-person handling.
 * In third person the camera is then moved back along the rotation set here (see {@link CameraClipEvent}), and
 * mirrored for the front view. Rendering, culling and the HUD use the result. Targeting
 * ({@code Minecraft.pick}) still uses the entity's own rotation.</p>
 */
public final class CameraSetupEvent extends Event {
    private final Camera camera;
    private final Entity entity;
    private final float partialTicks;
    private float yaw;
    private float pitch;
    private Vec3 position;

    public CameraSetupEvent(Camera camera, Entity entity, float partialTicks, float yaw, float pitch, Vec3 position) {
        this.camera = camera;
        this.entity = entity;
        this.partialTicks = partialTicks;
        this.yaw = yaw;
        this.pitch = pitch;
        this.position = position;
    }

    public Camera getCamera() {
        return camera;
    }

    /**
     * The camera entity, usually the local player.
     */
    public Entity getEntity() {
        return entity;
    }

    public float getPartialTicks() {
        return partialTicks;
    }

    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    /**
     * Eye position before the third-person offset.
     */
    public Vec3 getPosition() {
        return position;
    }

    public void setPosition(Vec3 position) {
        this.position = position;
    }
}
