package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import dev.cheat.client.mixin.LocalPlayerAccessor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec2;

/**
 * Fired once per tick after vanilla turned the movement keys into the player's movement input, before the
 * player jumps and moves. Change the input here, for example to remove the item-use slowdown (NoSlow).
 *
 * <p><b>When:</b> at the end of {@code LocalPlayer.applyInput()}, called from {@code LivingEntity.aiStep()}.
 * Only while the player is the camera entity (not while spectating another entity). Vanilla's
 * {@code modifyInput()} already applied: the 0.98 factor, the item-use slowdown, the sneak slowdown and the
 * square-movement correction. The values set here are used right after by the jump and by
 * {@code travel()}.</p>
 *
 * <p>{@link #getStrafe()} is {@code xxa} (positive = left), {@link #getForward()} is {@code zza}
 * (positive = forward).</p>
 */
public final class MoveInputEvent extends Event {
    private final LocalPlayer player;
    private final Vec2 rawInput;
    private final boolean itemSlowdown;
    private final boolean sneakSlowdown;
    private float strafe;
    private float forward;
    private boolean jumping;

    public MoveInputEvent(LocalPlayer player, Vec2 rawInput, boolean itemSlowdown, boolean sneakSlowdown,
                          float strafe, float forward, boolean jumping) {
        this.player = player;
        this.rawInput = rawInput;
        this.itemSlowdown = itemSlowdown;
        this.sneakSlowdown = sneakSlowdown;
        this.strafe = strafe;
        this.forward = forward;
        this.jumping = jumping;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    /**
     * The input from the keys ({@code input.getMoveVector()}), before any slowdown. {@code x} is strafe,
     * {@code y} is forward.
     */
    public Vec2 getRawInput() {
        return rawInput;
    }

    /**
     * Whether vanilla slowed the input down because the player is using an item (eating, blocking, bow, ...).
     */
    public boolean isItemSlowdown() {
        return itemSlowdown;
    }

    /**
     * Whether vanilla slowed the input down because the player is sneaking or crawling.
     */
    public boolean isSneakSlowdown() {
        return sneakSlowdown;
    }

    /**
     * Computes the input the way vanilla's {@code modifyInput()} does, with each slowdown switched on or off.
     * {@code computeInput(isItemSlowdown(), isSneakSlowdown())} gives vanilla's result.
     */
    public Vec2 computeInput(boolean itemSlowdown, boolean sneakSlowdown) {
        if (rawInput.lengthSquared() == 0.0F) return rawInput;
        Vec2 input = rawInput.scale(0.98F);
        if (itemSlowdown) input = input.scale(((LocalPlayerAccessor) player).invokeItemUseSpeedMultiplier());
        if (sneakSlowdown) input = input.scale((float) player.getAttributeValue(Attributes.SNEAKING_SPEED));
        return LocalPlayerAccessor.invokeModifyInputSpeedForSquareMovement(input);
    }

    public float getStrafe() {
        return strafe;
    }

    public void setStrafe(float strafe) {
        this.strafe = strafe;
    }

    public float getForward() {
        return forward;
    }

    public void setForward(float forward) {
        this.forward = forward;
    }

    /**
     * Sets strafe and forward from a vector ({@code x} = strafe, {@code y} = forward).
     */
    public void setInput(Vec2 input) {
        this.strafe = input.x;
        this.forward = input.y;
    }

    public boolean isJumping() {
        return jumping;
    }

    public void setJumping(boolean jumping) {
        this.jumping = jumping;
    }
}
