package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * Lets modules replace parts of any text the client draws (NameProtect), without changing the text itself: chat,
 * tab list, scoreboard, name tags, screens and the HUD.
 *
 * <p><b>When:</b> on the render thread, every time {@code Font} prepares a text to draw
 * ({@code Font.prepareText}) or measures one ({@code Font.width}), so centered and right-aligned text lines up.
 * Only posted when a handler is subscribed. This runs for every text on screen every frame: keep handlers cheap,
 * for example {@code if (event.getText().contains(name)) event.replace(name, "Me")}.</p>
 *
 * <p>Replacements apply in the order they are added, to the plain text without formatting codes. The replacement
 * takes the style (color, bold, ...) of the first replaced character. Line wrapping ({@code Font.split}) still uses
 * the original text, so a much longer replacement can overflow a wrapped line.</p>
 */
public final class TextReplaceEvent extends Event {
    private final String text;
    private final List<String[]> replacements = new ArrayList<>(2);

    public TextReplaceEvent(String text) {
        this.text = text;
    }

    /**
     * The plain text, without formatting.
     */
    public String getText() {
        return text;
    }

    /**
     * Replaces every occurrence of {@code target} (case-sensitive) with {@code replacement}.
     */
    public void replace(String target, String replacement) {
        if (!target.isEmpty() && !target.equals(replacement)) replacements.add(new String[]{target, replacement});
    }

    /**
     * The replacements as {@code {target, replacement}} pairs, in order.
     */
    public List<String[]> getReplacements() {
        return replacements;
    }
}
