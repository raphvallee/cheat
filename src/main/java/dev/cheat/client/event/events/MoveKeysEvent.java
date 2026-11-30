package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

/**
 * Lets modules press or release the movement keys for the player without touching the real keyboard (Eagle, Sneak,
 * Scaffold, AutoWalk, AntiAFK, Parkour, SnapTap, AutoDodge, InventoryMove, Twerk).
 *
 * <p><b>When:</b> once per tick on the client thread, in {@code LocalPlayer.aiStep()}, right after
 * {@code input.tick()} read the keys into {@code input.keyPresses} and {@code input.getMoveVector()}. Nothing has
 * used the new keys yet. In world only, also while riding.</p>
 *
 * <p><b>What the keys drive</b> (same tick unless noted):</p>
 * <ul>
 *     <li>The move vector: the raw input of {@link MoveInputEvent}, the sprint direction check of
 *     {@link SprintEvent} and the movement in {@code travel()}. It is recomputed from the keys the way
 *     {@code KeyboardInput} does (normalized, so diagonals have length 1) unless {@link #setMoveVector(Vec2)} is
 *     called.</li>
 *     <li>{@link #isJump()}: jumping, the creative flight toggle and the elytra start.</li>
 *     <li>{@link #isShift()}: {@code isShiftKeyDown()}, swimming down and flying down. It is sent to the server with
 *     the other keys in {@code ServerboundPlayerInputPacket} by {@code sendChanges()} (only when the keys changed),
 *     which is how the server learns that the player sneaks. Crouching (pose, sneak slowdown, edge back-off) is
 *     computed at the start of {@code aiStep()} from the previous tick's shift key, so a change here makes the
 *     player crouch from the next tick on.</li>
 *     <li>{@link #isSprint()}: starts sprinting when {@link SprintEvent} allows it.</li>
 * </ul>
 *
 * <p><b>Compared with {@link MoveInputEvent}:</b> this event changes which keys count as pressed; everything vanilla
 * does with keys (the server's input state, sneaking, jumping, the sprint key) follows. {@link MoveInputEvent} fires
 * later in the same tick and only changes the resulting {@code xxa}/{@code zza}, after vanilla's item-use and
 * sneak slowdowns. A move vector changed here still goes through those slowdowns.</p>
 */
public final class MoveKeysEvent extends Event {
    private final LocalPlayer player;
    private boolean forward;
    private boolean backward;
    private boolean left;
    private boolean right;
    private boolean jump;
    private boolean shift;
    private boolean sprint;
    private Vec2 moveVector;
    private boolean moveVectorSet;
    private boolean keysChanged;

    public MoveKeysEvent(LocalPlayer player, Input keys, Vec2 moveVector) {
        this.player = player;
        this.forward = keys.forward();
        this.backward = keys.backward();
        this.left = keys.left();
        this.right = keys.right();
        this.jump = keys.jump();
        this.shift = keys.shift();
        this.sprint = keys.sprint();
        this.moveVector = moveVector;
    }

    private static float impulse(boolean positive, boolean negative) {
        return positive == negative ? 0.0F : positive ? 1.0F : -1.0F;
    }

    public LocalPlayer getPlayer() {
        return player;
    }

    /**
     * The key presses as vanilla's {@link Input} record.
     */
    public Input getInput() {
        return new Input(forward, backward, left, right, jump, shift, sprint);
    }

    /**
     * Replaces every key press at once.
     */
    public void setInput(Input input) {
        forward = input.forward();
        backward = input.backward();
        left = input.left();
        right = input.right();
        jump = input.jump();
        shift = input.shift();
        sprint = input.sprint();
        keysChanged = true;
    }

    /**
     * The movement vector ({@code x} = strafe, positive is left; {@code y} = forward). Recomputed from the
     * direction keys after a key change, unless set with {@link #setMoveVector(Vec2)}.
     */
    public Vec2 getMoveVector() {
        if (keysChanged && !moveVectorSet) {
            moveVector = new Vec2(impulse(left, right), impulse(forward, backward)).normalized();
            keysChanged = false;
        }
        return moveVector;
    }

    /**
     * Sets the movement vector directly, for example for analog movement. Key changes no longer recompute it.
     */
    public void setMoveVector(Vec2 moveVector) {
        this.moveVector = moveVector;
        this.moveVectorSet = true;
    }

    public boolean isForward() {
        return forward;
    }

    public void setForward(boolean forward) {
        this.forward = forward;
        keysChanged = true;
    }

    public boolean isBackward() {
        return backward;
    }

    public void setBackward(boolean backward) {
        this.backward = backward;
        keysChanged = true;
    }

    public boolean isLeft() {
        return left;
    }

    public void setLeft(boolean left) {
        this.left = left;
        keysChanged = true;
    }

    public boolean isRight() {
        return right;
    }

    public void setRight(boolean right) {
        this.right = right;
        keysChanged = true;
    }

    public boolean isJump() {
        return jump;
    }

    public void setJump(boolean jump) {
        this.jump = jump;
    }

    /**
     * The sneak key.
     */
    public boolean isShift() {
        return shift;
    }

    public void setShift(boolean shift) {
        this.shift = shift;
    }

    public boolean isSprint() {
        return sprint;
    }

    public void setSprint(boolean sprint) {
        this.sprint = sprint;
    }
}
