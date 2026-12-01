package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Lets modules change the boost of a firework rocket used while gliding (ExtendedFirework, faster elytra boosts).
 *
 * <p><b>When:</b> on the client thread, once per tick while a rocket is attached to the gliding local player, in
 * {@code FireworkRocketEntity.tick()}, when the rocket sets the player's velocity. {@link #getVelocity()} starts as
 * vanilla's boosted velocity: the old velocity pulled toward 1.5 blocks per tick in the look direction.</p>
 *
 * <p>The rocket's life time (flight duration) is not changed. The server simulates its own rocket; a much faster
 * flight is corrected or flagged.</p>
 */
public final class FireworkBoostEvent extends Event {
    private final LocalPlayer player;
    private final FireworkRocketEntity rocket;
    private final Vec3 previous;
    private Vec3 velocity;

    public FireworkBoostEvent(LocalPlayer player, FireworkRocketEntity rocket, Vec3 previous, Vec3 velocity) {
        this.player = player;
        this.rocket = rocket;
        this.previous = previous;
        this.velocity = velocity;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    public FireworkRocketEntity getRocket() {
        return rocket;
    }

    /**
     * The velocity before the boost.
     */
    public Vec3 getPrevious() {
        return previous;
    }

    public Vec3 getVelocity() {
        return velocity;
    }

    public void setVelocity(Vec3 velocity) {
        this.velocity = velocity;
    }
}
