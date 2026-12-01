package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;

/**
 * Lets modules change how the crosshair block target is found: stop at fluids (LiquidPlace) or replace the result,
 * for example with a raycast that passes through some blocks (GhostHand).
 *
 * <p><b>When:</b> on the client thread, every frame and tick the crosshair target is picked, in
 * {@code LocalPlayer.pick()} (from {@code raycastHitResult}), instead of the block raycast
 * {@code cameraEntity.pick(range, partialTicks, false)}. The entity raycast that follows still runs, and wins when an
 * entity is closer than the block result. Weapons with an {@code attack_range} component try their own raycast
 * first.</p>
 *
 * <ul>
 *     <li>{@link #setIncludeFluids(boolean)}: the vanilla raycast stops at fluid surfaces, so blocks can be placed
 *     against water and lava (the server must accept the placement).</li>
 *     <li>{@link #setResult(HitResult)}: replaces the raycast result and skips the vanilla raycast. A hit further
 *     than the block interaction range becomes a miss in vanilla's range filter.</li>
 * </ul>
 */
public final class BlockPickEvent extends Event {
    private final Entity cameraEntity;
    private final double range;
    private final float partialTicks;
    private boolean includeFluids;
    private HitResult result;

    public BlockPickEvent(Entity cameraEntity, double range, float partialTicks, boolean includeFluids) {
        this.cameraEntity = cameraEntity;
        this.range = range;
        this.partialTicks = partialTicks;
        this.includeFluids = includeFluids;
    }

    public Entity getCameraEntity() {
        return cameraEntity;
    }

    /**
     * The raycast length: the larger of the block and entity interaction ranges.
     */
    public double getRange() {
        return range;
    }

    public float getPartialTicks() {
        return partialTicks;
    }

    public boolean isIncludeFluids() {
        return includeFluids;
    }

    public void setIncludeFluids(boolean includeFluids) {
        this.includeFluids = includeFluids;
    }

    /**
     * The replacement result, {@code null} to run the vanilla raycast.
     */
    public HitResult getResult() {
        return result;
    }

    public void setResult(HitResult result) {
        this.result = result;
    }
}
