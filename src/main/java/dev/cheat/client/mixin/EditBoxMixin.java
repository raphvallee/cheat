package dev.cheat.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cheat.client.Client;
import dev.cheat.client.event.events.EditBoxTextEvent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EditBox.class)
public abstract class EditBoxMixin {
    /**
     * {@code applyFormat} is only used to draw the text, before and after the cursor.
     */
    @ModifyReturnValue(method = "applyFormat", at = @At("RETURN"))
    private FormattedCharSequence cheat$onText(FormattedCharSequence formatted, @Local(argsOnly = true) String text,
                                               @Local(argsOnly = true) int offset) {
        if (!Client.hasListeners(EditBoxTextEvent.class)) return formatted;
        return Client.events().post(new EditBoxTextEvent((EditBox) (Object) this, text, offset, formatted)).getFormatted();
    }
}
