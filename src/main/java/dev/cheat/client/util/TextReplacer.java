package dev.cheat.client.util;

import dev.cheat.client.Client;
import dev.cheat.client.event.events.TextReplaceEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import java.util.Arrays;
import java.util.List;

/**
 * Applies {@link TextReplaceEvent} to the text {@code Font} draws. Used by {@code FontMixin}.
 */
public final class TextReplacer {
    private TextReplacer() {
    }

    public static boolean isActive() {
        return Client.hasListeners(TextReplaceEvent.class);
    }

    public static String apply(String text) {
        if (text.isEmpty() || !isActive()) return text;
        List<String[]> replacements = Client.events().post(new TextReplaceEvent(text)).getReplacements();
        for (String[] r : replacements) text = text.replace(r[0], r[1]);
        return text;
    }

    public static FormattedCharSequence apply(FormattedCharSequence sequence) {
        if (!isActive()) return sequence;

        // Flatten into code points with their style.
        int[][] cps = {new int[32]};
        Style[][] styles = {new Style[32]};
        int[] size = {0};
        sequence.accept((index, style, codePoint) -> {
            if (size[0] == cps[0].length) {
                cps[0] = Arrays.copyOf(cps[0], size[0] * 2);
                styles[0] = Arrays.copyOf(styles[0], size[0] * 2);
            }
            cps[0][size[0]] = codePoint;
            styles[0][size[0]] = style;
            size[0]++;
            return true;
        });
        if (size[0] == 0) return sequence;

        List<String[]> replacements = Client.events()
                .post(new TextReplaceEvent(new String(cps[0], 0, size[0]))).getReplacements();
        if (replacements.isEmpty()) return sequence;

        int[] codePoints = Arrays.copyOf(cps[0], size[0]);
        Style[] charStyles = Arrays.copyOf(styles[0], size[0]);
        for (String[] r : replacements) {
            int[] target = r[0].codePoints().toArray();
            int[] replacement = r[1].codePoints().toArray();
            int[] outCps = new int[codePoints.length + Math.max(0, replacement.length - target.length) * codePoints.length];
            Style[] outStyles = new Style[outCps.length];
            int out = 0;
            for (int i = 0; i < codePoints.length; ) {
                if (matches(codePoints, i, target)) {
                    Style style = charStyles[i];
                    for (int cp : replacement) {
                        outCps[out] = cp;
                        outStyles[out++] = style;
                    }
                    i += target.length;
                } else {
                    outCps[out] = codePoints[i];
                    outStyles[out++] = charStyles[i++];
                }
            }
            codePoints = Arrays.copyOf(outCps, out);
            charStyles = Arrays.copyOf(outStyles, out);
        }

        int[] finalCps = codePoints;
        Style[] finalStyles = charStyles;
        return sink -> {
            for (int i = 0; i < finalCps.length; i++) {
                if (!sink.accept(i, finalStyles[i], finalCps[i])) return false;
            }
            return true;
        };
    }

    private static boolean matches(int[] text, int start, int[] target) {
        if (start + target.length > text.length) return false;
        for (int j = 0; j < target.length; j++) {
            if (text[start + j] != target[j]) return false;
        }
        return true;
    }
}
