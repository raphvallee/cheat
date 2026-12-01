package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.AttackEvent;
import dev.cheat.client.event.events.BlockBreakEvent;
import dev.cheat.client.event.events.BlockBreakProgressEvent;
import dev.cheat.client.event.events.InteractEvent;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Attack, interaction and block breaking hooks. The client game mode only exists for the local player.
 */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    @Shadow
    private boolean isDestroying;
    @Shadow
    private BlockPos destroyBlockPos;
    @Shadow
    private float destroyProgress;

    // ---------------------------------------------------------------- attack (AttackEvent)

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void cheat$onAttackPre(Player player, Entity entity, CallbackInfo ci) {
        if (Client.isReady() && Client.events().post(new AttackEvent(AttackEvent.State.PRE, player, entity)).isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "attack", at = @At("RETURN"))
    private void cheat$onAttackPost(Player player, Entity entity, CallbackInfo ci) {
        if (Client.isReady()) Client.events().post(new AttackEvent(AttackEvent.State.POST, player, entity));
    }

    // ---------------------------------------------------------------- interaction (InteractEvent)

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void cheat$onInteractEntity(Player player, Entity entity, EntityHitResult hitResult, InteractionHand hand,
                                        CallbackInfoReturnable<InteractionResult> cir) {
        cheat$interact(new InteractEvent(InteractEvent.Type.ENTITY, hand, entity, null), cir);
    }

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void cheat$onInteractBlock(LocalPlayer player, InteractionHand hand, BlockHitResult blockHit,
                                       CallbackInfoReturnable<InteractionResult> cir) {
        cheat$interact(new InteractEvent(InteractEvent.Type.BLOCK, hand, null, blockHit), cir);
    }

    @Inject(method = "useItem", at = @At("HEAD"), cancellable = true)
    private void cheat$onInteractItem(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        cheat$interact(new InteractEvent(InteractEvent.Type.ITEM, hand, null, null), cir);
    }

    @Unique
    private static void cheat$interact(InteractEvent event, CallbackInfoReturnable<InteractionResult> cir) {
        if (Client.isReady() && Client.events().post(event).isCancelled()) cir.setReturnValue(InteractionResult.PASS);
    }

    // ---------------------------------------------------------------- block breaking (BlockBreakEvent, BlockBreakProgressEvent)

    @Inject(method = "startDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void cheat$onBreakStart(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (Client.isReady() && Client.events().post(
                new BlockBreakEvent(BlockBreakEvent.Type.START, pos, direction)).isCancelled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "stopDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void cheat$onBreakAbort(CallbackInfo ci) {
        if (Client.isReady() && isDestroying && Client.events().post(
                new BlockBreakEvent(BlockBreakEvent.Type.ABORT, destroyBlockPos, null)).isCancelled()) {
            ci.cancel();
        }
    }

    @WrapOperation(method = "continueDestroyBlock", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getDestroyProgress(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F"))
    private float cheat$onBreakProgress(BlockState state, Player player, BlockGetter level, BlockPos pos,
                                        Operation<Float> original) {
        float delta = original.call(state, player, level, pos);
        if (!Client.isReady()) return delta;
        return Client.events().post(new BlockBreakProgressEvent(pos, state, destroyProgress, delta)).getDelta();
    }
}
