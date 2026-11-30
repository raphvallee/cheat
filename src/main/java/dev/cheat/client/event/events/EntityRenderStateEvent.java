package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;

/**
 * Fired after an entity's render state was extracted, before it is drawn. Change the state to change how the entity
 * looks this frame (Chams, glow outline, rotation preview). The entity itself is not changed.
 *
 * <p><b>When:</b> every frame, for every entity that will be drawn, in
 * {@code EntityRenderDispatcher.extractEntity()} (main thread). Also for the few entities vanilla extracts for other
 * uses (trial spawner display, item pickup animation).</p>
 *
 * <p>Examples, on fields of {@link #getState()}:</p>
 * <ul>
 *     <li>{@code outlineColor = 0xFFFF0000}: draw the glowing outline in red.</li>
 *     <li>{@code isInvisible = false}: draw invisible entities.</li>
 *     <li>Rotation preview: for the local player in third person, set {@link LivingEntityRenderState#bodyRot},
 *     {@code yRot} (head yaw relative to the body) and {@code xRot} (pitch) from the rotation sent in
 *     {@link MotionEvent}, so the own model shows the server-side rotation.</li>
 * </ul>
 *
 * @see EntitySubmitEvent
 * @see EntityCullEvent
 */
public final class EntityRenderStateEvent extends Event {
    private final Entity entity;
    private final EntityRenderState state;
    private final float partialTicks;

    public EntityRenderStateEvent(Entity entity, EntityRenderState state, float partialTicks) {
        this.entity = entity;
        this.state = state;
        this.partialTicks = partialTicks;
    }

    public Entity getEntity() {
        return entity;
    }

    /**
     * The extracted state. Its class depends on the entity, for example {@code AvatarRenderState} for players and
     * {@link LivingEntityRenderState} for mobs.
     */
    public EntityRenderState getState() {
        return state;
    }

    public float getPartialTicks() {
        return partialTicks;
    }
}
