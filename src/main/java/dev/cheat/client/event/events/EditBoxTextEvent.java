package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.util.FormattedCharSequence;

/**
 * Lets modules change how the text of a text field is drawn, without changing its value (TextFieldProtect: hide
 * passwords and server addresses while streaming).
 *
 * <p><b>When:</b> every frame on the render thread, for each visible {@code EditBox} with text, in
 * {@code EditBox.extractWidgetRenderState()}: once for the part before the cursor and once for the part after it
 * (each a substring of the visible text). {@link #getText()} is that part, {@link #getFormatted()} vanilla's styled
 * result (after the box's own formatters, for example command highlighting).</p>
 *
 * <p>Vanilla places the cursor and selection by the width of the real text, so replace characters with ones of a
 * similar width, for example {@code FormattedCharSequence.forward("*".repeat(text.length()), Style.EMPTY)}.
 * {@link TextReplaceEvent} also sees this text when it is drawn.</p>
 */
public final class EditBoxTextEvent extends Event {
    private final EditBox box;
    private final String text;
    private final int offset;
    private FormattedCharSequence formatted;

    public EditBoxTextEvent(EditBox box, String text, int offset, FormattedCharSequence formatted) {
        this.box = box;
        this.text = text;
        this.offset = offset;
        this.formatted = formatted;
    }

    public EditBox getBox() {
        return box;
    }

    public String getText() {
        return text;
    }

    /**
     * Index of {@link #getText()} in the whole value ({@code box.getValue()}).
     */
    public int getOffset() {
        return offset;
    }

    public FormattedCharSequence getFormatted() {
        return formatted;
    }

    public void setFormatted(FormattedCharSequence formatted) {
        this.formatted = formatted;
    }
}
