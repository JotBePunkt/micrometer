package io.micrometer.core.instrument

import io.micrometer.core.instrument.distribution.HistogramSupport
import kotlin.time.Duration
import kotlin.time.toJavaDuration

private typealias Builder<B, T> = HistogramSupport.HistogramSupportBuilder<B, T>

/**
 * Statistics emanating from a timer like max, percentiles, and histogram counts decay
 * over time to give greater weight to recent samples (exception: histogram counts are
 * cumulative for those systems that expect cumulative histogram buckets). Samples are
 * accumulated to such statistics in ring buffers which rotate after this expiry, with
 * a buffer length of {@link #distributionStatisticBufferLength(Integer)}, hence
 * complete expiry happens after this expiry * buffer length.
 * @param expiry The amount of time samples are accumulated to a histogram before it
 * is reset and rotated.
 * @return This builder.
 */
fun <B : Builder<B, T>, T : Any> Builder<B, T>.distributionStatisticExpiry(
    expiry: Duration
): B =
    this.distributionStatisticExpiry(expiry.toJavaDuration())

