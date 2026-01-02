package io.micrometer.core.instrument

import io.micrometer.core.instrument.Meter.MeterBuilder

/**
 * adds the given pairs as tags
 * @return the builder
 */
fun <T : MeterBuilder<T>> MeterBuilder<T>.tags(
    vararg tags: Pair<String, String>
) = tags(tags.map { it.toTag() })

/**
 * adds the given pair as tag
 * @return the builder
 */
fun <T : MeterBuilder<T>> MeterBuilder<T>.tag(
    tag: Pair<String, String>
) = tags(tag)


/**
 * Registers (creates a new or gets an existing one if already exists) Meters
 * using the provided pairs as tags.
 * @param tags Tags to attach to the Meter about to be registered
 * @return A new or existing Meter
 */
fun <T : Meter> Meter.MeterProvider<T>.withTags(
    vararg tags: Pair<String, String>
): T = withTags(tags.map { it.toTag() })

/**
 * Registers (creates a new or gets an existing one if already exists) Meters
 * using the provided pair as tag.
 * @param tags Tag to attach to the Meter about to be registered
 * @return A new or existing Meter
 */
fun <T : Meter> Meter.MeterProvider<T>.withTag(
    tag: Pair<String, String>
): T = withTags(tag)

private fun Pair<String, String>.toTag() =
    Tag.of(first, second)
