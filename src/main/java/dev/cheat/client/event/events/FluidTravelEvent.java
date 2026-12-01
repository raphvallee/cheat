package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.material.FluidState;

/**
 * Lets modules decide whether the player moves with fluid physics (NoSlow in water and lava, Jesus variants).
 *
 * <p><b>When:</b> on the client thread, once per tick at the start of {@code LivingEntity.travel()} for the local
 * player (not while riding), where vanilla picks between {@code travelInFluid} (water or lava: low speed, strong
 * drag, slow sinking), elytra gliding and {@code travelInAir}. {@link #isFluidTravel()} starts as vanilla's
 * {@code shouldTravelInFluid()}: in water or lava and affected by fluids.</p>
 *
 * <p>Set to {@code false} to move as on land or in the air while in a fluid. Only the movement changes: swimming,
 * the fluid current ({@link PushEvent}), the jump-to-swim-up and the breath are separate. Servers check movement
 * speed in fluids.</p>
 */
public final class FluidTravelEvent extends Event {
    private final LocalPlayer player;
    private final FluidState fluid;
    private boolean fluidTravel;

    public FluidTravelEvent(LocalPlayer player, FluidState fluid, boolean fluidTravel) {
        this.player = player;
        this.fluid = fluid;
        this.fluidTravel = fluidTravel;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    /**
     * The fluid at the player's block position (may be empty when only the feet touch a fluid).
     */
    public FluidState getFluid() {
        return fluid;
    }

    public boolean isFluidTravel() {
        return fluidTravel;
    }

    public void setFluidTravel(boolean fluidTravel) {
        this.fluidTravel = fluidTravel;
    }
}
