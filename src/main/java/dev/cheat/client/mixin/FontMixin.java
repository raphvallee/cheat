package dev.cheat.client.mixin;

import dev.cheat.client.util.TextReplacer;
import net.minecraft.client.gui.Font;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Text replacement ({@link dev.cheat.client.event.events.TextReplaceEvent}) for drawing and for measuring, so
 * layouts that center or align text use the replaced width.
 */
@Mixin(Font.class)
public abstract class FontMixin {
    @Shadow
    public abstract int width(FormattedCharSequence text);

    @ModifyVariable(method = "prepareText(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;",
            at = @At("HEAD"), argsOnly = true)
    private String cheat$replaceDrawnString(String text) {
        return TextReplacer.apply(text);
    }

    @ModifyVariable(method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;",
            at = @At("HEAD"), argsOnly = true)
    private FormattedCharSequence cheat$replaceDrawnSequence(FormattedCharSequence text) {
        return TextReplacer.apply(text);
    }

    @ModifyVariable(method = "width(Ljava/lang/String;)I", at = @At("HEAD"), argsOnly = true)
    private String cheat$replaceMeasuredString(String text) {
        return TextReplacer.apply(text);
    }

    @ModifyVariable(method = "width(Lnet/minecraft/util/FormattedCharSequence;)I", at = @At("HEAD"), argsOnly = true)
    private FormattedCharSequence cheat$replaceMeasuredSequence(FormattedCharSequence text) {
        return TextReplacer.apply(text);
    }

    /**
     * Components are measured through their visual order, which goes through the sequence overload above.
     */
    @Inject(method = "width(Lnet/minecraft/network/chat/FormattedText;)I", at = @At("HEAD"), cancellable = true)
    private void cheat$replaceMeasuredText(FormattedText text, CallbackInfoReturnable<Integer> cir) {
        if (TextReplacer.isActive()) cir.setReturnValue(width(Language.getInstance().getVisualOrder(text)));
    }
}
