package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.world.entity.Entity;

/**
 * Lets modules grow (or shrink) an entity's hitbox when the crosshair target is picked, so it is easier to hit
 * (Hitboxes). Only the targeting changes; the entity's real bounding box and its drawing do not.
 *
 * <p><b>When:</b> every frame and tick the crosshair target is picked ({@code Minecraft.pick} via
 * {@code LocalPlayer.raycastHitResult}), once per entity near the view ray, in
 * {@code ProjectileUtil.getEntityHitResult()} where vanilla grows the bounding box by
 * {@code entity.getPickRadius()}. {@link #getMargin()} starts as that value (0 for most entities).</p>
 *
 * <p>Margins up to {@value #MAX_SEARCH_MARGIN} blocks are found: while a handler is subscribed, the area searched
 * for entities around the view ray is that much larger than vanilla's. Weapons with their own attack range
 * component (spears) use a different raycast and are not affected.</p>
 */
public final class HitboxEvent extends Event {
    /**
     * Largest margin that is guaranteed to be found, in blocks.
     */
    public static final double MAX_SEARCH_MARGIN = 3.0;

    private final Entity entity;
    private float margin;

    public HitboxEvent(Entity entity, float margin) {
        this.entity = entity;
        this.margin = margin;
    }

    public Entity getEntity() {
        return entity;
    }

    /**
     * How much the bounding box grows on every side, in blocks.
     */
    public float getMargin() {
        return margin;
    }

    public void setMargin(float margin) {
        this.margin = margin;
    }
}
