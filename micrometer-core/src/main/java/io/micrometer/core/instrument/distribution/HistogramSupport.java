/*
 * Copyright 2017 VMware, Inc.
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
package io.micrometer.core.instrument.distribution;

import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.Timer;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.Arrays;

public interface HistogramSupport extends Meter {

    /**
     * Summary statistics should be published off of a single snapshot instance so that,
     * for example, there isn't disagreement between the distribution's bucket counts
     * because more events continue to stream in.
     *
     * @return A snapshot of all distribution statistics at a point in time.
     */
    HistogramSnapshot takeSnapshot();

    /**
     * Summary statistics should be published off of a single snapshot instance so that,
     * for example, there isn't disagreement between the distribution's bucket counts
     * because more events continue to stream in.
     *
     * @param supportsAggregablePercentiles Ignored. The determination of aggregable
     *                                      percentile support is now made up front.
     * @return A snapshot of all distribution statistics at a point in time.
     * @deprecated Use {@link #takeSnapshot()}.
     */
    @Deprecated
    default HistogramSnapshot takeSnapshot(boolean supportsAggregablePercentiles) {
        return takeSnapshot();
    }

    /**
     * Common interface for all builder that creates meters of type HistogramSupport
     *
     * @param <B> the builder type
     * @param <T> the type of the histogram
     */
    interface HistogramSupportBuilder<B extends HistogramSupportBuilder<B, T>, T>
        extends Meter.MeterBuilder<B> {

        /**
         * Produces an additional time series for each requested percentile. This
         * percentile is computed locally, and so can't be aggregated with percentiles
         * computed across other dimensions (e.g. in a different instance). Use
         * {@link #publishPercentileHistogram()} to publish a histogram that can be used
         * to generate aggregable percentile approximations.
         *
         * @param percentiles Percentiles to compute and publish. The 95th percentile
         *                    should be expressed as {@code 0.95}.
         * @return This builder.
         */
        B publishPercentiles(double... percentiles);

        /**
         * Determines the number of digits of precision to maintain on the dynamic range
         * histogram used to compute percentile approximations. The higher the degrees of
         * precision, the more accurate the approximation is at the cost of more memory.
         *
         * @param digitsOfPrecision The digits of precision to maintain for percentile
         *                          approximations.
         * @return This builder.
         */
        B percentilePrecision(Integer digitsOfPrecision);

        /**
         * Adds histogram buckets used to generate aggregable percentile approximations in
         * monitoring systems that have query facilities to do so (e.g. Prometheus'
         * {@code histogram_quantile}, Atlas' {@code :percentiles}).
         *
         * @return This builder.
         */
        default B publishPercentileHistogram() {
            return publishPercentileHistogram(true);
        }

        /**
         * Adds histogram buckets used to generate aggregable percentile approximations in
         * monitoring systems that have query facilities to do so (e.g. Prometheus'
         * {@code histogram_quantile}, Atlas' {@code :percentiles}).
         *
         * @param enabled Determines whether percentile histograms should be published.
         * @return This builder.
         */
        B publishPercentileHistogram(Boolean enabled);

        /**
         * Publish at a minimum a histogram containing your defined service level
         * objective (SLO) boundaries. When used in conjunction with
         * {@link Timer.Builder#publishPercentileHistogram()}, the boundaries defined here
         * are included alongside other buckets used to generate aggregable percentile
         * approximations.
         *
         * @param slos Publish SLO boundaries in the set of histogram buckets shipped to
         *             the monitoring system.
         * @return This builder.
         * @since 1.5.0
         */
        B serviceLevelObjectives(T... slos);

        /**
         * Sets the minimum value that this timer is expected to observe. Sets a lower bound
         * on histogram buckets that are shipped to monitoring systems that support aggregable
         * percentile approximations.
         *
         * @param min The minimum value that this timer is expected to observe.
         * @return This builder.
         */
        B minimumExpectedValue(@Nullable T min);

        /**
         * Sets the maximum value that this timer is expected to observe. Sets an upper bound
         * on histogram buckets that are shipped to monitoring systems that support aggregable
         * percentile approximations.
         *
         * @param max The maximum value that this timer is expected to observe.
         * @return This builder.
         */
        B maximumExpectedValue(@Nullable T max);

        /**
         * Statistics emanating from a timer like max, percentiles, and histogram counts decay
         * over time to give greater weight to recent samples (exception: histogram counts are
         * cumulative for those systems that expect cumulative histogram buckets). Samples are
         * accumulated to such statistics in ring buffers which rotate after this expiry, with
         * a buffer length of {@link #distributionStatisticBufferLength(Integer)}, hence
         * complete expiry happens after this expiry * buffer length.
         *
         * @param expiry The amount of time samples are accumulated to a histogram before it
         *               is reset and rotated.
         * @return This builder.
         */
        B distributionStatisticExpiry(@Nullable Duration expiry);

        /**
         * Statistics emanating from a timer like max, percentiles, and histogram counts decay
         * over time to give greater weight to recent samples (exception: histogram counts are
         * cumulative for those systems that expect cumulative histogram buckets). Samples are
         * accumulated to such statistics in ring buffers which rotate after
         * {@link #distributionStatisticExpiry(Duration)}, with this buffer length.
         *
         * @param bufferLength The number of histograms to keep in the ring buffer.
         * @return This builder.
         */
        B distributionStatisticBufferLength(@Nullable Integer bufferLength);
    }

    abstract class AbstractHistogramSupportBuilder<B extends HistogramSupportBuilder<B, T>, T>
        extends AbstractBuilder<B> implements HistogramSupportBuilder<B, T> {

        protected final DistributionStatisticConfig.Builder distributionConfigBuilder = DistributionStatisticConfig.builder();

        protected AbstractHistogramSupportBuilder(String name) {
            super(name);
        }


        //Todo: remove final
        @Override
        public final B publishPercentiles(@Nullable double... percentiles) {
            this.distributionConfigBuilder.percentiles(percentiles);
            return (B) this;
        }

        //Todo: remove final
        @Override
        public final B percentilePrecision(Integer digitsOfPrecision) {
            this.distributionConfigBuilder.percentilePrecision(digitsOfPrecision);
            return (B) this;
        }

        //Todo: remove final
        @Override
        public final B publishPercentileHistogram(Boolean enabled) {
            this.distributionConfigBuilder.percentilesHistogram(enabled);
            return (B) this;
        }

        //Todo: remove final
        @Override
        public final B distributionStatisticExpiry(@Nullable Duration expiry) {
            this.distributionConfigBuilder.expiry(expiry);
            return (B) this;
        }

        //Todo: remove final
        @Override
        public final B distributionStatisticBufferLength(@Nullable Integer bufferLength) {
            this.distributionConfigBuilder.bufferLength(bufferLength);
            return (B) this;
        }

        //Todo: remove final
        public final B minimumExpectedValue(@Nullable T min) {
            this.distributionConfigBuilder.minimumExpectedValue(toDouble(min));
            return (B) this;
        }

        //Todo: remove final
        public final B maximumExpectedValue(@Nullable T max) {
            this.distributionConfigBuilder.maximumExpectedValue(toDouble(max));
            return (B) this;
        }

        @Override
        //Todo: remove final
        public final B serviceLevelObjectives(T... slos) {
            distributionConfigBuilder.serviceLevelObjectives(
                Arrays.stream(slos)
                    .mapToDouble(this::toDouble)
                    .toArray()
            );
            return (B) this;
        }

        /**
         * transforms the type T into a double that can be handled by the
         * distribution config builder
         */
        protected abstract @Nullable Double toDouble(@Nullable T d);
    }

}
