package dev.cheat.client.event.events;

import dev.cheat.client.event.Event;
import net.minecraft.world.attribute.EnvironmentAttribute;

/**
 * Lets modules change the environment values the client renders with: sky, fog and cloud color, sun, moon and star
 * angles, star brightness, light colors, and more (CustomAmbience, time-of-day visuals).
 *
 * <p><b>When:</b> on the client thread, every read of an attribute through the main camera's
 * {@code EnvironmentAttributeProbe.getValue(attribute, partialTicks)}: the sky ({@code SkyRenderer}), the
 * atmospheric fog color, clouds, the lightmap and the music. Several times per frame. Only built while a handler is
 * subscribed. Server-side reads (mob spawning, beds, ...) do not go through the camera probe.</p>
 *
 * <p>Compare {@link #getAttribute()} with the constants in
 * {@code net.minecraft.world.attribute.EnvironmentAttributes} (for example {@code SKY_COLOR}, a {@code Vector3fc};
 * {@code SUN_ANGLE}, a {@code Float} in degrees) and set a value of the same type.</p>
 */
public final class EnvironmentAttributeEvent extends Event {
    private final EnvironmentAttribute<?> attribute;
    private Object value;

    public EnvironmentAttributeEvent(EnvironmentAttribute<?> attribute, Object value) {
        this.attribute = attribute;
        this.value = value;
    }

    public EnvironmentAttribute<?> getAttribute() {
        return attribute;
    }

    public boolean is(EnvironmentAttribute<?> attribute) {
        return this.attribute == attribute;
    }

    /**
     * The value for {@code attribute} if this event is about it, otherwise {@code null}.
     */
    @SuppressWarnings("unchecked")
    public <V> V getValue(EnvironmentAttribute<V> attribute) {
        return this.attribute == attribute ? (V) value : null;
    }

    public Object getValue() {
        return value;
    }

    /**
     * Sets the value if this event is about {@code attribute}; the type check makes a wrong value a compile error.
     */
    public <V> void setValue(EnvironmentAttribute<V> attribute, V value) {
        if (this.attribute == attribute) this.value = value;
    }
}
