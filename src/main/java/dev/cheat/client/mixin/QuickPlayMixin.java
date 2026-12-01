package dev.cheat.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.quickplay.QuickPlay;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(QuickPlay.class)
public abstract class QuickPlayMixin {
    /**
     * {@code --quickPlaySingleplayer <name>} creates the world when it does not exist yet (creative, cheats on),
     * instead of showing the "invalid identifier" error screen.
     */
    @Inject(method = "joinSingleplayerWorld", at = @At("HEAD"), cancellable = true)
    private static void cheat$createMissingWorld(Minecraft minecraft, String identifier, CallbackInfo ci) {
        if (StringUtil.isBlank(identifier) || minecraft.getLevelSource().levelExists(identifier)) return;
        LevelSettings settings = new LevelSettings(identifier, GameType.CREATIVE,
                LevelSettings.DifficultySettings.DEFAULT, true, WorldDataConfiguration.DEFAULT);
        minecraft.createWorldOpenFlows().createFreshLevel(identifier, settings, WorldOptions.defaultWithRandomSeed(),
                WorldPresets::createNormalWorldDimensions, new TitleScreen());
        ci.cancel();
    }
}
