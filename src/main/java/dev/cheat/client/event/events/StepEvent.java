package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Fired when the player steps up a block edge (Step bypass packets, ReverseStep timing).
 *
 * <p><b>When:</b> on the client thread, inside {@code Entity.collide()} for the local player, when vanilla chose a
 * step-up movement because it gets further than the movement without stepping. The player has not moved yet.
 * {@link #getMovement()} is the movement {@code move()} will apply; its {@code y} is the height stepped up
 * (minus a fall that was cut short).</p>
 *
 * <p>Change the movement to undo or shorten the step, for example {@code getMovement().with(Axis.Y, 0)} would
 * walk into the wall instead. The step height is {@link StepHeightEvent}.</p>
 */
public final class StepEvent extends Event {
    private final LocalPlayer player;
    private final Vec3 requested;
    private Vec3 movement;

    public StepEvent(LocalPlayer player, Vec3 requested, Vec3 movement) {
        this.player = player;
        this.requested = requested;
        this.movement = movement;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    /**
     * The movement {@code move()} asked for, before collisions.
     */
    public Vec3 getRequested() {
        return requested;
    }

    public Vec3 getMovement() {
        return movement;
    }

    public void setMovement(Vec3 movement) {
        this.movement = movement;
    }
}
