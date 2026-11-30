package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.world.entity.Entity;

/**
 * Decides whether an entity is drawn at all. Vanilla skips entities outside the view frustum and entities in chunk
 * sections that are hidden behind other sections (occlusion culling), so an entity behind a mountain is not drawn
 * even with a through-walls render type. Set {@link #setVisible(boolean)} to {@code true} to draw it anyway.
 *
 * <p><b>When:</b> every frame, for every entity in the level, in {@code LevelExtractor.isEntityVisible()}. The
 * camera entity in first person and other local players are still skipped afterwards.</p>
 */
public final class EntityCullEvent extends Event {
    private final Entity entity;
    private boolean visible;

    public EntityCullEvent(Entity entity, boolean visible) {
        this.entity = entity;
        this.visible = visible;
    }

    public Entity getEntity() {
        return entity;
    }

    /**
     * Starts as vanilla's answer.
     */
    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }
}
