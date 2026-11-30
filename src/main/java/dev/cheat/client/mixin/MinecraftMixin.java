package dev.cheat.client.mixin;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.Render3DEvent;
import dev.cheat.client.event.events.TickEvent;
import dev.cheat.client.event.events.WorldChangeEvent;
import net.minecraft.CrashReport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lifecycle, game loop, world rendering and world change hooks.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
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

    // World rendering: runs while the per-frame gizmo collector is open, so Gizmos.* draws in-world
    @Inject(method = "renderFrame", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;extract(Lnet/minecraft/client/DeltaTracker;Z)V"))
    private void cheat$onRender3D(boolean advanceGameTime, CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (!Client.isReady() || minecraft.level == null || minecraft.player == null) return;
        Client.events().post(new Render3DEvent(minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true)));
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
