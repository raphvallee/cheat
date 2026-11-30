package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.ScreenOpenEvent;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @WrapMethod(method = "setScreen")
    private void cheat$onSetScreen(Screen screen, Operation<Void> original) {
        if (!Client.isReady()) {
            original.call(screen);
            return;
        }
        ScreenOpenEvent event = Client.events().post(new ScreenOpenEvent(screen));
        if (!event.isCancelled()) original.call(event.getScreen());
    }
}
