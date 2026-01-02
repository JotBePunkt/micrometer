package io.micrometer.core.instrument

import io.micrometer.common.util.internal.logging.WarnThenDebugLogger
import java.util.concurrent.TimeUnit.NANOSECONDS
import java.util.function.Supplier
import kotlin.time.Duration

/**
 * Updates the statistics kept by the timer with the specified amount.
 * @param duration Duration of a single event being measured by this timer.
 */
fun Timer.record(duration: Duration) = this.record(
    duration.inWholeNanoseconds, NANOSECONDS
)

fun <T> Timer.record(block: () -> T): T = this.record(Supplier { block() })

/**
 * Executes the given block and records the time that was taken when this timer
 * provides also implements [Timer.ClockProvider], which all Timers provided by
 * Micrometer does. If the timer does not implement the [Timer.ClockProvider]
 * interface, [Clock.SYSTEM] is taken for backwards compatibility
 *
 */
suspend inline fun <T> Timer.record(block: suspend () -> T): T {
    val clock = if (this is Timer.ClockProvider)
        this.clock
    else {
        _noClockProviderLogger.log {
            "${this::class.simpleName} does not " +
                    "implement io.micrometer.core.instrument.Timer.ClockProvider. " +
                    "Clock.SYSTEM is used instead"
        }
        Clock.SYSTEM
    }

    val start = clock.monotonicTime()
    try {
        return block()
    } finally {
        val end = clock.monotonicTime()
        record(end - start, NANOSECONDS)
    }
}

/**
 * Wrap the given block so that it is timed when invoked.
 *
 * @param block The block function to time when it is invoked.
 * @return The wrapped function.
 */
fun <T> Timer.wrap(block: suspend () -> T) = suspend { record(block) }

val _noClockProviderLogger = WarnThenDebugLogger(Timer::class.java)
