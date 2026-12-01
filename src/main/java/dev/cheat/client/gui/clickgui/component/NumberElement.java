package dev.cheat.client.gui.clickgui.component;

import com.mojang.blaze3d.platform.InputConstants;
import dev.cheat.client.gui.clickgui.Theme;
import dev.cheat.client.module.setting.NumberSetting;
import dev.cheat.client.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.math.BigDecimal;

/**
 * Slider: click or drag to set, right click to reset to default.
 * A {@link NumberSetting#typed() typed} setting is a text field instead: click, type a number, Enter to apply.
 * A {@link NumberSetting#asSlider(double) range} setting has two ends: click or drag moves the closest one.
 */
public final class NumberElement extends SettingElement<NumberSetting> {
    /**
     * Longest text that can be typed: sign, integer digits of the widest bound, then separator and the step's decimals.
     */
    private final int maxInputLength;
    /**
     * Whether the step has decimals, so a separator may be typed.
     */
    private final boolean decimal;

    private boolean dragging;
    /**
     * For a range: whether the right end is the one being dragged.
     */
    private boolean draggingHigh;
    /**
     * Text being typed, or {@code null} when not editing.
     */
    private String input;

    public NumberElement(NumberSetting setting) {
        super(setting);

        // valueOf uses the shortest decimal form (0.1 stays 0.1), unlike new BigDecimal(double).
        int intLength = Math.max(integerDigits(setting.getMin()), integerDigits(setting.getMax()));
        int decimals = Math.max(0, BigDecimal.valueOf(setting.getStep()).stripTrailingZeros().scale());
        int sign = setting.getMin() < 0 ? 1 : 0;
        decimal = decimals > 0;
        maxInputLength = sign + intLength + (decimal ? decimals + 1 : 0);
    }

    private static int integerDigits(double value) {
        return BigDecimal.valueOf(Math.abs(value)).toBigInteger().toString().length();
    }

    private static String format(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }

    @Override
    public int height() {
        return setting.isTyped() ? Theme.ROW_HEIGHT : Theme.SLIDER_HEIGHT;
    }

    @Override
    public void render(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        if (setting.isTyped()) {
            background(g, mouseX, mouseY);
            boolean blink = System.currentTimeMillis() / 500 % 2 == 0;
            String value = input == null ? setting.display() : input + (blink ? "_" : " ");
            nameAndValue(g, value, input == null ? Theme.TEXT_DIM : Theme.accent());
            return;
        }
        background(g, mouseX, mouseY);
        nameAndValue(g, setting.display(), Theme.TEXT_DIM);
        int trackX = x + Theme.PADDING + 2;
        int trackWidth = width - Theme.PADDING * 2 - 2;
        int trackY = y + height() - 4;
        RenderUtil.rect(g, trackX, trackY, trackWidth, 2, Theme.SLIDER_TRACK);
        if (setting.isSlider()) {
            int lowX = trackX + (int) Math.round(trackWidth * setting.getPercent());
            int highX = trackX + (int) Math.round(trackWidth * setting.getHighPercent());
            RenderUtil.rect(g, lowX, trackY, highX - lowX, 2, Theme.accent());
            // Ends to grab
            RenderUtil.rect(g, lowX - 1, trackY - 1, 2, 4, Theme.TEXT);
            RenderUtil.rect(g, highX - 1, trackY - 1, 2, 4, Theme.TEXT);
            return;
        }
        RenderUtil.rect(g, trackX, trackY, (int) Math.round(trackWidth * setting.getPercent()), 2, Theme.accent());
    }

    private double percentAt(double mouseX) {
        int trackX = x + Theme.PADDING + 2;
        int trackWidth = width - Theme.PADDING * 2 - 2;
        return (mouseX - trackX) / trackWidth;
    }

    private void update(double mouseX) {
        double percent = percentAt(mouseX);
        if (!setting.isSlider()) setting.setPercent(percent);
        else if (draggingHigh) setting.setHighPercent(percent);
        else setting.setPercent(percent);
    }

    /**
     * Picks the range end closest to the click; when both ends overlap, the side clicked decides.
     */
    private boolean closestIsHigh(double mouseX) {
        double percent = percentAt(mouseX);
        double low = setting.getPercent();
        double high = setting.getHighPercent();
        if (low == high) return percent > high;
        return Math.abs(percent - high) < Math.abs(percent - low);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!hovered(mouseX, mouseY)) {
            // Clicking elsewhere applies what was typed.
            commit();
            return false;
        }
        if (button == LEFT) {
            if (setting.isTyped()) {
                if (input == null) startEditing();
                else commit();
            } else {
                    dragging = true;
                    draggingHigh = setting.isSlider() && closestIsHigh(mouseX);
                    update(mouseX);
            }
            return true;
        }
        if (button == RIGHT) {
            stopEditing();
            setting.reset();
            return true;
        }
        return false;
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (button == LEFT) dragging = false;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (dragging) update(mouseX);
    }

    @Override
    public void defocus() {
        dragging = false;
        commit();
    }

    @Override
    public boolean isListening() {
        return input != null;
    }

    @Override
    public boolean keyPressed(int key) {
        if (input == null) return false;
        switch (key) {
            case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> commit();
            case InputConstants.KEY_ESCAPE -> stopEditing();
            case InputConstants.KEY_BACKSPACE -> {
                if (!input.isEmpty()) input = input.substring(0, input.length() - 1);
            }
        }
        return true;
    }

    @Override
    public boolean charTyped(int codepoint) {
        if (input == null) return false;
        boolean digit = codepoint >= '0' && codepoint <= '9';
        boolean separator = decimal && (codepoint == '.' || codepoint == ',') && input.indexOf('.') < 0;
        boolean minus = codepoint == '-' && input.isEmpty() && setting.getMin() < 0;
        if ((digit || separator || minus) && input.length() < maxInputLength) {
            input += separator ? '.' : String.valueOf((char) codepoint);
        }
        return true;
    }

    /**
     * Starts editing and turns on SDL text input, without which {@link #charTyped(int)} never receives characters.
     */
    private void startEditing() {
        input = "";
        Minecraft.getInstance().textInputManager().startTextInput(this);
    }

    /**
     * Stops editing without applying and turns SDL text input back off.
     */
    private void stopEditing() {
        if (input == null) return;
        input = null;
        Minecraft.getInstance().textInputManager().stopTextInput(this);
    }

    /**
     * Applies the typed value (clamped to the setting's range); an empty or invalid entry keeps the old value.
     */
    private void commit() {
        if (input == null) return;
        String typed = input;
        stopEditing();
        if (typed.isEmpty() || typed.equals(".") || typed.equals("-") || typed.equals("-.")) return;
        try {
            setting.parse(typed);
        } catch (IllegalArgumentException ignored) {
            // Keep the previous value.
        }
    }

    @Override
    public String getDescription(double mouseX, double mouseY) {
        String description = super.getDescription(mouseX, mouseY);
        if (!hovered(mouseX, mouseY)) return description;
        String hint;
        if (setting.isSlider()) hint = "Drag either end to set the range. Right click to reset.";
        else if (setting.isTyped()) hint = "Click, type a number (" + format(setting.getMin()) + "-" + format(setting.getMax()) + ") and press Enter. Right click to reset.";
        else return description;
        return description == null ? hint : description + " " + hint;
    }
}
