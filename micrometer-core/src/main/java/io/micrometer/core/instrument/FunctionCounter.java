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
package io.micrometer.core.instrument;

import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.function.ToDoubleFunction;

/**
 * A counter that tracks a monotonically increasing function.
 *
 * @author Jon Schneider
 */
public interface FunctionCounter extends Meter {

    static <T> Builder<T> builder(String name, T obj, ToDoubleFunction<T> f) {
        return new Builder<>(name, obj, f);
    }

    /**
     * @return The cumulative count since this counter was created.
     */
    double count();

    @Override
    default Iterable<Measurement> measure() {
        return Collections.singletonList(new Measurement(this::count, Statistic.COUNT));
    }

    /**
     * Fluent builder for function counters.
     *
     * @param <T> The type of the state object from which the counter value is extracted.
     */
    class Builder<T> extends AbstractBuilder<Builder<T>> {

        private final ToDoubleFunction<T> f;

        private Tags tags = Tags.empty();

        private final T obj;

        private @Nullable String description;

        private @Nullable String baseUnit;

        private Builder(String name, T obj, ToDoubleFunction<T> f) {
            super(name);
            this.obj = obj;
            this.f = f;
        }

        /**
         * Add the function counter to a single registry, or return an existing function
         * counter in that registry. The returned function counter will be unique for each
         * registry, but each registry is guaranteed to only create one function counter
         * for the same combination of name and tags.
         * @param registry A registry to add the function counter to, if it doesn't
         * already exist.
         * @return A new or existing function counter.
         */
        public FunctionCounter register(MeterRegistry registry) {
            return registry.more().counter(new Meter.Id(name, tags, baseUnit, description, Type.COUNTER), obj, f);
        }

    }

}
