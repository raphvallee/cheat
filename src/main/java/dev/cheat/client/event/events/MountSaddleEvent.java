package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.world.entity.Mob;

/**
 * Lets modules steer mounts without a saddle (EntityControl).
 *
 * <p><b>When:</b> on the client thread, every call of {@code Mob.isSaddled()} on a mob whose first passenger is the
 * local player. Horses, donkeys, mules, camels, nautiluses, pigs and striders use it to decide whether the rider
 * controls them ({@code getControllingPassenger}), for jumping and dashing. {@link #isSaddled()} starts as whether a
 * saddle is equipped.</p>
 *
 * <p>Pigs and striders also need a carrot / warped fungus on a stick. The server decides who controls the mount; it
 * only accepts the client's vehicle movement when it agrees, so this works on servers that do not check the saddle
 * (or in singleplayer for the client-side prediction only).</p>
 */
public final class MountSaddleEvent extends Event {
    private final Mob mount;
    private boolean saddled;

    public MountSaddleEvent(Mob mount, boolean saddled) {
        this.mount = mount;
        this.saddled = saddled;
    }

    public Mob getMount() {
        return mount;
    }

    public boolean isSaddled() {
        return saddled;
    }

    public void setSaddled(boolean saddled) {
        this.saddled = saddled;
    }
}
