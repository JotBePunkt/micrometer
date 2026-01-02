/*
 * Copyright 2020 VMware, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.micrometer.core.instrument;

import io.micrometer.core.instrument.distribution.DistributionStatisticConfig;
import io.micrometer.core.instrument.distribution.HistogramSupport;
import io.micrometer.core.instrument.distribution.pause.PauseDetector;
import org.jspecify.annotations.Nullable;

import java.time.Duration;

/**
 * Base builder for {@link Timer}.
 *
 * @param <B> builder type
 * @author Jon Schneider
 * @since 1.6.0
 */
@SuppressWarnings("unchecked")
public abstract class AbstractTimerBuilder<B extends AbstractTimerBuilder<B>>
    extends HistogramSupport.AbstractHistogramSupportBuilder<B, Duration> {

    private static final Duration DEFAULT_MINIMUM_EXPECTED_DURATION = Duration.ofMillis(1);

    private static final Duration DEFAULT_MAXIMUM_EXPECTED_DURATION = Duration.ofSeconds(30);

    /**
     * Default {@link DistributionStatisticConfig} used with {@link Timer} if not
     * overridden.
     */
    static final DistributionStatisticConfig DEFAULT_DISTRIBUTION_CONFIG = DistributionStatisticConfig.builder()
        .minimumExpectedValue((double) DEFAULT_MINIMUM_EXPECTED_DURATION.toNanos())
        .maximumExpectedValue((double) DEFAULT_MAXIMUM_EXPECTED_DURATION.toNanos())
        .build();


    protected final DistributionStatisticConfig.Builder distributionConfigBuilder;

    protected @Nullable PauseDetector pauseDetector;

    protected AbstractTimerBuilder(String name) {
        super(name);
        this.distributionConfigBuilder = new DistributionStatisticConfig.Builder();
        minimumExpectedValue(DEFAULT_MINIMUM_EXPECTED_DURATION);
        maximumExpectedValue(DEFAULT_MAXIMUM_EXPECTED_DURATION);
    }

    /**
     * Publish at a minimum a histogram containing your defined service level objective
     * (SLO) boundaries. When used in conjunction with
     * {@link AbstractTimerBuilder#publishPercentileHistogram()}, the boundaries defined
     * here are included alongside other buckets used to generate aggregable percentile
     * approximations.
     * @param sla Publish SLO boundaries in the set of histogram buckets shipped to the
     * monitoring system.
     * @return This builder.
     * @deprecated Use {{@link #serviceLevelObjectives(Duration...)}} instead. "Service
     * Level Agreement" is more formally the agreement between an engineering organization
     * and the business. Service Level Objectives are set more conservatively than the SLA
     * to provide some wiggle room while still satisfying the business requirement. SLOs
     * are the threshold we intend to measure against, then.
     */
    @Deprecated
    public B sla(Duration @Nullable ... sla) {
        return serviceLevelObjectives(sla);
    }

    /**
     * Sets the pause detector implementation to use for this timer. Can also be
     * configured on a registry-level with
     * {@link MeterRegistry.Config#pauseDetector(PauseDetector)}.
     * @param pauseDetector The pause detector implementation to use.
     * @return This builder.
     * @see io.micrometer.core.instrument.distribution.pause.NoPauseDetector
     * @see io.micrometer.core.instrument.distribution.pause.ClockDriftPauseDetector
     */
    public B pauseDetector(@Nullable PauseDetector pauseDetector) {
        this.pauseDetector = pauseDetector;
        return (B) this;
    }

    @Override
    protected @Nullable Double toDouble(@Nullable Duration d) {
        if (d == null) {
            return null;
        } else {
            return (double) d.toNanos();
        }
    }
}
