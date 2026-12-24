package io.micrometer.core.instrument;

import org.jspecify.annotations.Nullable;

/**
 * Common builder class for all meters and multi gauges.
 */
@SuppressWarnings("unchecked")
public abstract class AbstractBuilder<B extends AbstractBuilder<B>> {

    protected final String name;

    protected Tags tags = Tags.empty();

    protected @Nullable String description;

    protected AbstractBuilder(String name) {
        this.name = name;
    }

    //TODO: Remove the finals, its just a marker for all overrides

    /**
     * @param tags Must be an even number of arguments representing key/value pairs of
     *             tags.
     * @return The custom meter builder with added tags.
     */
    final public B tags(String... tags) {
        return tags(Tags.of(tags));
    }

    /**
     * @param tags Tags to add to the eventual meter.
     * @return The custom meter builder with added tags.
     */
    final public B tags(Iterable<Tag> tags) {
        this.tags = this.tags.and(tags);
        return (B) this;
    }

    /**
     * @param key   The tag key.
     * @param value The tag value.
     * @return The custom meter builder with a single added tag.
     */
    final public B tag(String key, String value) {
        this.tags = tags.and(key, value);
        return (B) this;
    }

    /**
     * @param description Description text of the eventual meter.
     * @return The custom meter builder with added description.
     */
    final public B description(@Nullable String description) {
        this.description = description;
        return (B) this;
    }

    /**
     * Base class for builders of meters that support custom base units.
     * Note: Meters that measure Time (e.g. Timers or TimeGauge) use
     *
     * @param <B>
     */
    public static class WithBaseUnit<B extends WithBaseUnit<B>> extends AbstractBuilder<B> {

        protected @Nullable String baseUnit;

        protected WithBaseUnit(String name) {
            super(name);
        }

        /**
         * @param unit Base unit of the eventual meter.
         * @return The custom meter builder with added base unit.
         */
        //TODO: Remove the final, its just a marker for all overrides
        final public B baseUnit(@Nullable String unit) {
            this.baseUnit = unit;
            return (B) this;
        }
    }
}
