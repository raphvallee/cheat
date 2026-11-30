package dev.cheat.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;

/**
 * Fabric client entrypoint (see {@code fabric.mod.json}). Fabric Loader calls it from the {@link Minecraft}
 * constructor, once the game directory is known. Shutdown and crash saving are hooked in
 * {@link dev.cheat.client.mixin.MinecraftMixin}.
 */
public final class ClientEntrypoint implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        try {
            Client.start(Minecraft.getInstance());
        } catch (Throwable t) {
            Client.LOGGER.error("{} failed to start, continuing as vanilla", Client.NAME, t);
        }
    }
}
