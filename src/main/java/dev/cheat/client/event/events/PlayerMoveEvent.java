package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;

/**
 * Lets modules change how far the player moves this time, without touching the velocity (Speed, Strafe,
 * TargetStrafe, Anchor, ElytraFly, Fly).
 *
 * <p><b>When:</b> on the client thread, at the start of {@code Entity.move(MoverType, Vec3)} for the local player,
 * before the cobweb slowdown, the edge back-off ({@link EdgeBackOffEvent}), block collisions and stepping. The
 * normal call is from {@code travel()} once per tick ({@link MoverType#SELF}, movement = the velocity); other types
 * are pistons, shulkers and the riptide lift.</p>
 *
 * <p>{@link #getMovement()} is the requested movement for this call; collisions still apply to the value set here.
 * The velocity ({@code getDeltaMovement()}) is not changed, so the next tick starts from vanilla's velocity again;
 * set the velocity too for a lasting change. With {@code noPhysics} (spectator) the movement is applied without
 * collisions.</p>
 */
public final class PlayerMoveEvent extends Event {
    private final LocalPlayer player;
    private final MoverType type;
    private Vec3 movement;

    public PlayerMoveEvent(LocalPlayer player, MoverType type, Vec3 movement) {
        this.player = player;
        this.type = type;
        this.movement = movement;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    public MoverType getType() {
        return type;
    }

    public Vec3 getMovement() {
        return movement;
    }

    public void setMovement(Vec3 movement) {
        this.movement = movement;
    }

    public void setMovement(double x, double y, double z) {
        this.movement = new Vec3(x, y, z);
    }
}
