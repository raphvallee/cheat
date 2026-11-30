package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lets modules change how blocks under or around the player affect its movement (NoSlow on soul sand and honey,
 * TerrainSpeed on ice, AntiBounce).
 *
 * <p><b>When:</b> on the client thread, for the local player only, once per call of:</p>
 * <ul>
 *     <li>{@link Kind#FRICTION}: {@code Block.getFriction()} of the block below, in
 *     {@code LivingEntity.travelInAir()} while on ground, once per tick. 0.6 for most blocks, 0.8 for slime,
 *     0.98 for ice and packed ice, 0.989 for blue ice. Higher keeps more speed between ticks and gives less control (ice).
 *     {@link #getState()} is the block below.</li>
 *     <li>{@link Kind#SPEED_FACTOR}: the return of {@code Player.getBlockSpeedFactor()}, at the end of
 *     {@code Entity.move()}: the horizontal velocity is multiplied by it. 0.4 on soul sand and honey, 1 elsewhere
 *     (after the {@code movement_efficiency} attribute; 1 while flying or gliding).</li>
 *     <li>{@link Kind#JUMP_FACTOR}: the return of {@code Entity.getBlockJumpFactor()}, inside the jump power. 0.5
 *     on honey, 1 elsewhere.</li>
 *     <li>{@link Kind#BOUNCE}: the bounce of the block landed on, in {@code Entity.restituteMovementAfterCollisions()}
 *     when falling onto it. 1 for slime, 0.75 for beds, 0 elsewhere; 0 stops the bounce. Only read when vanilla
 *     allows a bounce (falling faster than gravity, not sneaking). {@link #getState()} is the block landed on.</li>
 * </ul>
 *
 * <p>{@link #getState()} is {@code null} for the speed and jump factors, which combine the block inside and the
 * block below. Stuck-in-block slowdowns (cobweb, berry bush, powder snow) are {@link StuckInBlockEvent}.</p>
 */
public final class BlockPhysicsEvent extends Event {
    private final Kind kind;
    private final LocalPlayer player;
    private final BlockState state;
    private double value;

    public BlockPhysicsEvent(Kind kind, LocalPlayer player, BlockState state, double value) {
        this.kind = kind;
        this.player = player;
        this.state = state;
        this.value = value;
    }

    public Kind getKind() {
        return kind;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    /**
     * The block for {@link Kind#FRICTION} and {@link Kind#BOUNCE}, otherwise {@code null}.
     */
    public BlockState getState() {
        return state;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public enum Kind {FRICTION, SPEED_FACTOR, JUMP_FACTOR, BOUNCE}
}
