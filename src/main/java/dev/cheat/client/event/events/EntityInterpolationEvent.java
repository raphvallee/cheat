package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;
import net.minecraft.world.entity.Entity;

/**
 * Lets modules make entities jump straight to the position the server sent instead of gliding there
 * (NoInterpolation, Backtrack accuracy).
 *
 * <p><b>When:</b> on the client thread, when a movement or teleport packet for an entity is handled
 * ({@code Entity.moveOrInterpolateTo}, from {@code ClientPacketListener}), before the entity's interpolation handler
 * starts gliding toward the new position over a few ticks. Fired for every entity the server moves (players, mobs,
 * vehicles, projectiles). Only built while a handler is subscribed.</p>
 *
 * <p>Cancel to place the entity at the target position and rotation at once; a running interpolation is stopped.
 * Entities without interpolation (for example item frames) are not affected either way.</p>
 */
public final class EntityInterpolationEvent extends CancellableEvent {
    private final Entity entity;

    public EntityInterpolationEvent(Entity entity) {
        this.entity = entity;
    }

    public Entity getEntity() {
        return entity;
    }
}
