package io.micrometer.core.instrument

import io.micrometer.core.instrument.distribution.HistogramSupport
import java.time.Duration
import kotlin.time.toJavaDuration

private typealias JavaDuration = Duration
private typealias KotlinDuration = kotlin.time.Duration
private typealias TimerBuilder<B> = HistogramSupport.HistogramSupportBuilder<B, JavaDuration>

/**
 *  Publish at a minimum a histogram containing your defined service level
 *  objective (SLO) boundaries. When used in conjunction with
 *  {@link Timer.Builder#publishPercentileHistogram()}, the boundaries defined here
 *  are included alongside other buckets used to generate aggregable percentile
 *  approximations.
 *
 *  @param slos Publish SLO boundaries in the set of histogram buckets shipped to
 *               the monitoring system.
 *  @return This builder.
 */
// value classes like Kotlins Duration cannot be used as varargs therefor
// List<Duration> as workaround
fun <B : TimerBuilder<B>> TimerBuilder<B>.serviceLevelObjectives(
    slos: List<KotlinDuration>,
): TimerBuilder<B> = serviceLevelObjectives(
    *slos.map { it.toJavaDuration() }.toTypedArray()
)

/**
 * Sets the minimum value that this timer is expected to observe. Sets a lower bound
 * on histogram buckets that are shipped to monitoring systems that support aggregable
 * percentile approximations.
 * @param min The minimum value that this timer is expected to observe.
 * @return This builder.
 */
fun <B : TimerBuilder<B>> TimerBuilder<B>.minimumExpectedValue(min: KotlinDuration): B =
    this.minimumExpectedValue(min.toJavaDuration())

/**
 * Sets the maximum value that this timer is expected to observe. Sets an upper bound
 * on histogram buckets that are shipped to monitoring systems that support aggregable
 * percentile approximations.
 *
 * @param max The maximum value that this timer is expected to observe.
 * @return This builder.
 */
fun <B : TimerBuilder<B>> TimerBuilder<B>.maximumExpectedValue(max: KotlinDuration): B =
    maximumExpectedValue(max.toJavaDuration())
