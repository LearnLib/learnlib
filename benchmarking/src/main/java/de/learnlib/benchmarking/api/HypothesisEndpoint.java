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

import java.io.IOException;
import java.net.HttpURLConnection;

import de.learnlib.benchmarking.exception.ExperimentNotFoundException;
import de.learnlib.benchmarking.exception.ExperimentNotYetFinishedException;
import de.learnlib.benchmarking.exception.KindOrTypeMismatchException;
import io.avaje.http.api.Get;
import io.avaje.http.api.OpenAPIResponse;
import io.avaje.http.api.Post;
import io.avaje.http.api.Produces;

/**
 * Endpoint for hypothesis-specific actions.
 *
 * @param <HYP>
 *         the hypothesis (JSON-specification) type
 */
public interface HypothesisEndpoint<HYP> {

    /**
     * Return the current hypothesis of the given experiment. For a tester-based experiment, this call returns the
     * current hypothesis of the learner. For a runner-based experiment, this call returns the final hypothesis of the
     * whole experiment. Any other experiment type returns an error.
     *
     * @param id
     *         the experiment id
     *
     * @return the current hypothesis
     *
     * @throws IOException
     *         if reading the model fails
     */
    //<TAG>
    @Get("{id}")
    @OpenAPIResponse(responseCode = ExperimentNotFoundException.STATUS,
                     description = ExperimentNotFoundException.CONDITION)
    @OpenAPIResponse(responseCode = ExperimentNotYetFinishedException.STATUS,
                     description = ExperimentNotYetFinishedException.CONDITION)
    @OpenAPIResponse(responseCode = KindOrTypeMismatchException.STATUS,
                     description = KindOrTypeMismatchException.CONDITION)
    HYP getHypothesis(long id) throws IOException;

    /**
     * Return whether the given hypothesis is equivalent to the model of the specified experiment.
     *
     * @param id
     *         the experiment id
     * @param hypothesis
     *         the hypothesis to check
     *
     * @return {@code true} if the given hypothesis is equivalent to the model of the specified experiment,
     * {@code false} otherwise
     *
     * @throws IOException
     *         if reading the model fails
     */
    //<TAG>
    @Post("{id}")
    @Produces(statusCode = HttpURLConnection.HTTP_OK)
    @OpenAPIResponse(responseCode = ExperimentNotFoundException.STATUS,
                     description = ExperimentNotFoundException.CONDITION)
    @OpenAPIResponse(responseCode = KindOrTypeMismatchException.STATUS,
                     description = KindOrTypeMismatchException.CONDITION)
    boolean testEquivalence(long id, HYP hypothesis) throws IOException;

}
