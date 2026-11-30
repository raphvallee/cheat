package dev.cheat.client.event.events;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cheat.client.event.CancellableEvent;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

/**
 * Fired before an entity is submitted for drawing. Cancel it to skip vanilla's drawing (model, fire, shadow) and
 * submit the entity yourself, for example with a render type that ignores depth (Chams); or submit extra geometry
 * and let vanilla continue.
 *
 * <p><b>When:</b> every frame, for every entity state from {@link EntityRenderStateEvent}, in
 * {@code EntityRenderDispatcher.submit()}, before the pose stack is moved to the entity. {@link #getX()} /
 * {@link #getY()} / {@link #getZ()} are the entity position relative to the camera.</p>
 */
public final class EntitySubmitEvent extends CancellableEvent {
    private final EntityRenderState state;
    private final CameraRenderState camera;
    private final double x;
    private final double y;
    private final double z;
    private final PoseStack poseStack;
    private final SubmitNodeCollector collector;

    public EntitySubmitEvent(EntityRenderState state, CameraRenderState camera, double x, double y, double z,
                             PoseStack poseStack, SubmitNodeCollector collector) {
        this.state = state;
        this.camera = camera;
        this.x = x;
        this.y = y;
        this.z = z;
        this.poseStack = poseStack;
        this.collector = collector;
    }

    public EntityRenderState getState() {
        return state;
    }

    public CameraRenderState getCamera() {
        return camera;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public PoseStack getPoseStack() {
        return poseStack;
    }

    public SubmitNodeCollector getCollector() {
        return collector;
    }
}
