package dev.cheat.client.event.events;

import dev.cheat.client.event.CancellableEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Fired before the player interacts with an entity, a block or the held item (right click). Cancel to skip the
 * interaction and its packet.
 *
 * <p><b>When:</b> on the client thread, at the start of the {@code MultiPlayerGameMode} method, called from
 * {@code Minecraft.startUseItem()} or a module:</p>
 * <ul>
 *     <li>{@link Type#ENTITY}: {@code interact()}, before {@code ServerboundInteractPacket}.
 *     {@link #getEntity()} is the target.</li>
 *     <li>{@link Type#BLOCK}: {@code useItemOn()}, before {@code ServerboundUseItemOnPacket} (opening containers,
 *     placing blocks, using items on blocks). {@link #getBlockHit()} is the target.</li>
 *     <li>{@link Type#ITEM}: {@code useItem()}, before {@code ServerboundUseItemPacket} (eating, bows, ender pearls,
 *     ...).</li>
 * </ul>
 *
 * <p>A cancelled interaction returns {@code InteractionResult.PASS}, so {@code startUseItem()} goes on with the next
 * step (entity or block, then the item, then the off hand), as if vanilla had nothing to do.</p>
 */
public final class InteractEvent extends CancellableEvent {
    private final Type type;
    private final InteractionHand hand;
    private final Entity entity;
    private final BlockHitResult blockHit;

    public InteractEvent(Type type, InteractionHand hand, Entity entity, BlockHitResult blockHit) {
        this.type = type;
        this.hand = hand;
        this.entity = entity;
        this.blockHit = blockHit;
    }

    public Type getType() {
        return type;
    }

    public InteractionHand getHand() {
        return hand;
    }

    /**
     * The target of {@link Type#ENTITY}, otherwise {@code null}.
     */
    public Entity getEntity() {
        return entity;
    }

    /**
     * The target of {@link Type#BLOCK}, otherwise {@code null}.
     */
    public BlockHitResult getBlockHit() {
        return blockHit;
    }

    public enum Type {ENTITY, BLOCK, ITEM}
}
