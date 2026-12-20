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
package de.learnlib.benchmarking.api;

import de.learnlib.benchmarking.dto.StatisticsOutput;
import de.learnlib.benchmarking.exception.ExperimentNotFoundException;
import de.learnlib.benchmarking.exception.ExperimentNotYetFinishedException;
import io.avaje.http.api.Get;
import io.avaje.http.api.OpenAPIResponse;
import io.avaje.http.api.Path;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Endpoint for statistics-specific actions.
 */
@Path("statistics")
@SuppressWarnings("PMD.ImplicitFunctionalInterface") // cannot be functional due to generated subclasses
public interface StatisticsEndpoint {

    /**
     * Return the collected statistics of the given experiment.
     *
     * @param id
     *         the experiment id
     *
     * @return the collected statistics of the experiment
     */
    @Get("{id}")
    @Tag(name = "misc")
    @OpenAPIResponse(responseCode = ExperimentNotFoundException.STATUS,
                     description = ExperimentNotFoundException.CONDITION)
    @OpenAPIResponse(responseCode = ExperimentNotYetFinishedException.STATUS,
                     description = ExperimentNotYetFinishedException.CONDITION)
    StatisticsOutput getStatistics(long id);
}
