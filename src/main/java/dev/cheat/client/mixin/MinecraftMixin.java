package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.ClickEvent;
import dev.cheat.client.event.events.ClientTicksEvent;
import dev.cheat.client.event.events.MultiActionEvent;
import dev.cheat.client.event.events.ReducedDebugInfoEvent;
import dev.cheat.client.event.events.Render3DEvent;
import dev.cheat.client.event.events.TickEvent;
import dev.cheat.client.event.events.TimerEvent;
import dev.cheat.client.event.events.WorldChangeEvent;
import net.minecraft.CrashReport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lifecycle, game loop, world rendering and world change hooks.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    protected abstract boolean startAttack();

    // ---------------------------------------------------------------- lifecycle (startup: ClientEntrypoint)

    @Inject(method = "close", at = @At("HEAD"))
    private void cheat$onShutdown(CallbackInfo ci) {
        if (Client.isReady()) Client.get().shutdown();
    }

    @Inject(method = "emergencySaveAndCrash", at = @At("HEAD"))
    private void cheat$onCrash(CrashReport report, CallbackInfo ci) {
        if (!Client.isReady()) return;
        try {
            Client.get().shutdown();
        } catch (Throwable t) {
            Client.LOGGER.error("Could not save the config while crashing", t);
        }
    }

    // ---------------------------------------------------------------- game loop

    @Inject(method = "tick", at = @At("HEAD"))
    private void cheat$onTickPre(CallbackInfo ci) {
        if (Client.isReady()) Client.events().post(new TickEvent(TickEvent.State.PRE));
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void cheat$onTickPost(CallbackInfo ci) {
        if (Client.isReady()) Client.events().post(new TickEvent(TickEvent.State.POST));
    }

    // ---------------------------------------------------------------- timer (TimerEvent, ClientTicksEvent)

    @ModifyReturnValue(method = "getTickTargetMillis", at = @At("RETURN"))
    private float cheat$onTimer(float millis) {
        if (!Client.isReady()) return millis;
        float speed = Client.events().post(new TimerEvent()).getSpeed();
        return speed > 0.0F ? millis / speed : millis;
    }

    @ModifyExpressionValue(method = "runTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/DeltaTracker$Timer;advanceGameTime(J)I"))
    private int cheat$onClientTicks(int ticks) {
        return Client.isReady() ? Math.max(0, Client.events().post(new ClientTicksEvent(ticks)).getTicks()) : ticks;
    }

    @ModifyReturnValue(method = "showOnlyReducedInfo", at = @At("RETURN"))
    private boolean cheat$onReducedDebugInfo(boolean reduced) {
        return Client.isReady() ? Client.events().post(new ReducedDebugInfoEvent(reduced)).isReduced() : reduced;
    }

    // World rendering: runs while the per-frame gizmo collector is open, so Gizmos.* draws in-world
    @Inject(method = "renderFrame", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;extract(Lnet/minecraft/client/DeltaTracker;Z)V"))
    private void cheat$onRender3D(boolean advanceGameTime, CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (!Client.isReady() || minecraft.level == null || minecraft.player == null) return;
        Client.events().post(new Render3DEvent(minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true)));
    }

    // ---------------------------------------------------------------- clicks (ClickEvent, MultiActionEvent)

    @Unique
    private static boolean cheat$clickCancelled(ClickEvent.Type type, boolean down) {
        return Client.isReady() && Client.events().post(new ClickEvent(type, down)).isCancelled();
    }

    @Unique
    private static boolean cheat$multiAction(MultiActionEvent.Action action) {
        return Client.isReady() && Client.events().post(new MultiActionEvent(action)).isAllowed();
    }

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void cheat$onStartAttack(CallbackInfoReturnable<Boolean> cir) {
        if (cheat$clickCancelled(ClickEvent.Type.ATTACK, true)) cir.setReturnValue(false);
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void cheat$onContinueAttack(boolean down, CallbackInfo ci) {
        if (cheat$clickCancelled(ClickEvent.Type.CONTINUE_ATTACK, down)) ci.cancel();
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void cheat$onStartUseItem(CallbackInfo ci) {
        if (cheat$clickCancelled(ClickEvent.Type.USE, true)) ci.cancel();
    }

    @ModifyExpressionValue(method = "startUseItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;isDestroying()Z"))
    private boolean cheat$useWhileBreaking(boolean destroying) {
        return destroying && !cheat$multiAction(MultiActionEvent.Action.USE_WHILE_BREAKING);
    }

    @ModifyExpressionValue(method = "continueAttack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
    private boolean cheat$breakWhileUsing(boolean using) {
        return using && !cheat$multiAction(MultiActionEvent.Action.BREAK_WHILE_USING);
    }

    /**
     * Right before the "is using an item" branch, which drains the attack clicks without attacking.
     */
    @Inject(method = "handleKeybinds", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z", ordinal = 0))
    private void cheat$attackWhileUsing(CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (!minecraft.player.isUsingItem() || !cheat$multiAction(MultiActionEvent.Action.ATTACK_WHILE_USING)) return;
        while (minecraft.options.keyAttack.consumeClick()) startAttack();
    }

    // ---------------------------------------------------------------- world changes

    @Inject(method = "setLevel", at = @At("RETURN"))
    private void cheat$onSetLevel(ClientLevel level, CallbackInfo ci) {
        if (Client.isReady()) Client.events().post(new WorldChangeEvent(level));
    }

    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V", at = @At("HEAD"))
    private void cheat$onDisconnect(Screen nextScreen, boolean keepResourcePacks, boolean stopSound, CallbackInfo ci) {
        if (Client.isReady() && ((Minecraft) (Object) this).level != null)
            Client.events().post(new WorldChangeEvent(null));
    }

    @Inject(method = "clearClientLevel", at = @At("HEAD"))
    private void cheat$onClearLevel(Screen nextScreen, CallbackInfo ci) {
        if (Client.isReady() && ((Minecraft) (Object) this).level != null)
            Client.events().post(new WorldChangeEvent(null));
    }
}
