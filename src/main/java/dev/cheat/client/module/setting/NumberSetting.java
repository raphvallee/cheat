package dev.cheat.client.module.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A number in {@code [min, max]} snapped to {@code step}. Use step 1 for integers.
 * <p>
 * With {@link #asSlider(double)} it holds a range instead: {@link #get()} / {@link #getLow()} is the left end
 * and {@link #getHigh()} the right end.
 */
public final class NumberSetting extends Setting<Double> {
    private static final Pattern RANGE = Pattern.compile("\\s*(-?\\d*[.,]?\\d+)\\s*(?:-|\\s|to)\\s*(-?\\d*[.,]?\\d+)\\s*");

    private final double min;
    private final double max;
    private final double step;
    private String suffix = "";
    private boolean typed;
    private boolean slider;
    private double high;
    private double defaultHigh;

    public NumberSetting(String name, double defaultValue, double min, double max, double step) {
        super(name, defaultValue);
        if (min >= max || step <= 0) throw new IllegalArgumentException("Invalid range for " + name);
        this.min = min;
        this.max = max;
        this.step = step;
        set(defaultValue);
    }

    /**
     * Unit shown after the value, e.g. {@code "ms"} or {@code " blocks"}.
     */
    public NumberSetting withSuffix(String suffix) {
        this.suffix = suffix;
        return this;
    }

    /**
     * Edit this value in the ClickGUI by typing a number instead of dragging a slider.
     * Use it for values that should only change once confirmed, such as the GUI scale.
     */
    public NumberSetting typed() {
        if (slider) throw new IllegalStateException(getName() + " can't be both typed and a range slider");
        this.typed = true;
        return this;
    }

    public boolean isTyped() {
        return typed;
    }

    /**
     * Turns this setting into a range: the ClickGUI shows a slider with a left and a right end to drag.
     * The default value given to the constructor is the left end, {@code defaultHigh} the right end,
     * e.g. {@code number("CPS", 8, 1, 20, 1).asSlider(12)} for 8-12.
     */
    public NumberSetting asSlider(double defaultHigh) {
        if (typed) throw new IllegalStateException(getName() + " can't be both typed and a range slider");
        this.slider = true;
        this.defaultHigh = snap(Math.max(getDefault(), defaultHigh));
        this.high = this.defaultHigh;
        set(get());
        return this;
    }

    public boolean isSlider() {
        return slider;
    }

    @Override
    protected Double validate(Double value) {
        if (value.isNaN()) return get() != null ? get() : getDefault();
        double snapped = snap(value);
        return slider ? Math.min(snapped, high) : snapped;
    }

    /**
     * Clamps to {@code [min, max]}, snaps to {@code step} and strips floating point noise (0.30000000000000004 -> 0.3).
     */
    private double snap(double value) {
        double clamped = Math.max(min, Math.min(max, value));
        double snapped = min + Math.round((clamped - min) / step) * step;
        return BigDecimal.valueOf(Math.min(max, snapped)).setScale(decimals() + 2, java.math.RoundingMode.HALF_UP).doubleValue();
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getStep() {
        return step;
    }

    public int getInt() {
        return (int) Math.round(get());
    }

    public float getFloat() {
        return get().floatValue();
    }

    public double getDouble() {
        return get();
    }

    /**
     * Left end of the range (same as {@link #get()}).
     */
    public double getLow() {
        return get();
    }

    /**
     * Right end of the range; equals {@link #get()} when this is not a {@link #asSlider(double) slider}.
     */
    public double getHigh() {
        return slider ? high : get();
    }

    /**
     * Sets the right end, kept at or above the left end.
     */
    public void setHigh(double value) {
        if (!slider || Double.isNaN(value)) return;
        double validated = Math.max(get(), snap(value));
        if (validated == high) return;
        high = validated;
        notifyListeners();
    }

    /**
     * Sets both ends at once, in any order.
     */
    public void setRange(double a, double b) {
        if (!slider) {
            set(a);
            return;
        }
        double newHigh = snap(Math.max(a, b));
        boolean highChanged = newHigh != high;
        high = newHigh;
        double oldLow = get();
        set(Math.min(a, b));
        // set() only notifies when the left end changed.
        if (highChanged && oldLow == get()) notifyListeners();
    }

    /**
     * A random value in {@code [low, high]}, snapped to {@code step}.
     */
    public double getRandom() {
        double low = getLow();
        long steps = Math.round((getHigh() - low) / step);
        return steps <= 0 ? low : snap(low + ThreadLocalRandom.current().nextLong(steps + 1) * step);
    }

    @Override
    public void reset() {
        setRange(getDefault(), slider ? defaultHigh : getDefault());
    }

    /**
     * Position of the value (left end for a range) in the bounds, 0-1 (used by sliders).
     */
    public double getPercent() {
        return (get() - min) / (max - min);
    }

    public void setPercent(double percent) {
        set(min + (max - min) * Math.max(0, Math.min(1, percent)));
    }

    /**
     * Position of the right end in the bounds, 0-1.
     */
    public double getHighPercent() {
        return (getHigh() - min) / (max - min);
    }

    public void setHighPercent(double percent) {
        setHigh(min + (max - min) * Math.max(0, Math.min(1, percent)));
    }

    private int decimals() {
        BigDecimal s = BigDecimal.valueOf(step).stripTrailingZeros();
        return Math.max(0, s.scale());
    }

    private String format(double value) {
        return String.format(java.util.Locale.ROOT, "%." + decimals() + "f", value);
    }

    @Override
    public String display() {
        if (slider) return format(get()) + "-" + format(high) + suffix;
        return format(get()) + suffix;
    }

    @Override
    public void parse(String input) {
        if (slider) {
            Matcher m = RANGE.matcher(input);
            if (!m.matches()) {
                throw new IllegalArgumentException("Expected a range like \"" + format(min) + "-" + format(max) + "\" between " + min + " and " + max);
            }
            setRange(parseNumber(m.group(1)), parseNumber(m.group(2)));
            return;
        }
        try {
            set(parseNumber(input));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Expected a number between " + min + " and " + max);
        }
    }

    private static double parseNumber(String input) {
        return Double.parseDouble(input.trim().replace(',', '.'));
    }

    @Override
    public JsonElement toJson() {
        if (!slider) return new JsonPrimitive(get());
        JsonArray range = new JsonArray();
        range.add(get());
        range.add(high);
        return range;
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
            set(json.getAsDouble());
        } else if (slider && json.isJsonArray()) {
            JsonArray range = json.getAsJsonArray();
            if (range.size() == 2 && isNumber(range.get(0)) && isNumber(range.get(1))) {
                setRange(range.get(0).getAsDouble(), range.get(1).getAsDouble());
            }
        }
    }

    private static boolean isNumber(JsonElement json) {
        return json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber();
    }
}
