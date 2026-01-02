package io.micrometer.core.instrument

import io.micrometer.core.instrument.distribution.DistributionStatisticConfig
import io.micrometer.core.instrument.simple.SimpleMeterRegistry
import io.mockk.every
import io.mockk.impl.annotations.SpyK
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.time.Duration
import kotlin.time.Duration.Companion.seconds

@ExtendWith(MockKExtension::class)
class HistogramSupportBuilderExtensionsTest {

    @SpyK
    var registry: MeterRegistry = SimpleMeterRegistry()


    @Test
    fun testDistributionStatisticExpiry() {
        val slot = slot<DistributionStatisticConfig>()
        every { registry.summary(any(), capture(slot), any<Double>()) } returns mockk()

        val summary = DistributionSummary.builder("test")
            .distributionStatisticExpiry(10.seconds)
            .register(registry) as AbstractDistributionSummary

        verify { registry.summary(any(), any<DistributionStatisticConfig>(), any<Double>()) }

        assertThat(slot.captured.expiry).isEqualTo(Duration.ofSeconds(10))
    }


}
