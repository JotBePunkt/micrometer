package io.micrometer.core.instrument

/**
 * Executes the bock function and records the time taken.
 * @param block Function to execute and measure the execution time.
 * @return The return value of block
 */
suspend inline fun <T> LongTaskTimer.record(block: suspend () -> T): T {
    val sample = this.start()
    try {
        return block()
    } finally {
        sample.stop()
    }
}
