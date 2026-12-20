/* Copyright (C) 2013-2026 TU Dortmund University
 * This file is part of LearnLib <https://learnlib.de>.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.learnlib.benchmarking.util.filter;

import io.avaje.jex.http.Context;
import io.avaje.jex.http.HttpFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RequestLogger implements HttpFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(RequestLogger.class);
    private static final int NANOS_TO_MILLIS = 1_000_000;

    @Override
    public void filter(Context ctx, FilterChain chain) {
        final long startNanos = System.nanoTime();
        try {
            chain.proceed();
        } finally {
            final long duration = (System.nanoTime() - startNanos) / NANOS_TO_MILLIS;
            LOGGER.debug("{} request to '{}' returned with status '{}' after {}ms",
                         ctx.method(),
                         ctx.path(),
                         ctx.status(),
                         duration);
        }
    }
}
