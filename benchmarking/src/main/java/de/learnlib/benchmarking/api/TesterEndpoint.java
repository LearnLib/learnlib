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
import java.util.List;

import de.learnlib.benchmarking.dto.experiment.input.TesterExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import de.learnlib.benchmarking.exception.ExperimentNotFoundException;
import de.learnlib.benchmarking.exception.KindOrTypeMismatchException;
import de.learnlib.benchmarking.exception.ModelNotLoadableException;
import io.avaje.http.api.OpenAPIResponse;
import io.avaje.http.api.Post;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Endpoint for tester-specific actions.
 *
 * @param <CEOUT>
 *         output type of equivalence queries
 * @param <EXPOUT>
 *         output type of new experiments
 */
public interface TesterEndpoint<CEOUT, EXPOUT extends ExperimentOutput> {

    /**
     * Create a new experiment for testing custom tester implementations.
     *
     * @param data
     *         the parameters of the experiment
     *
     * @return an experiment descriptor for subsequent interactions
     *
     * @throws IOException
     *         if reading the specified model fails
     */
    //<TAG>
    @Post("experiment")
    @OpenAPIResponse(responseCode = ModelNotLoadableException.STATUS, description = ModelNotLoadableException.CONDITION)
    EXPOUT createExperiment(TesterExperimentInput data) throws IOException;

    /**
     * Check whether the provided test queries expose a counterexample between the current hypothesis and the SUL of the
     * given experiment. In case a counterexample is found, this call blocks until the subsequent hypothesis refinement
     * has finished. This means that after this call returns, a fresh hypothesis can be directly obtained. Only test
     * queries up until a counterexample has been found will be counted towards the experiment statistics.
     *
     * @param id
     *         the experiment id
     * @param testQueries
     *         the queries to check
     *
     * @return the test query (including the SUL's response) that exposed a behavioral mismatch, {@code null} (204)
     * otherwise
     *
     * @throws IOException
     *         if loading the suspended experiment fails
     */
    //<TAG>
    @Post("/counterexample/{id}")
    @OpenAPIResponse(responseCode = HttpURLConnection.HTTP_NO_CONTENT, description = "if no counterexample was found")
    @OpenAPIResponse(responseCode = ExperimentNotFoundException.STATUS,
                     description = ExperimentNotFoundException.CONDITION)
    @OpenAPIResponse(responseCode = KindOrTypeMismatchException.STATUS,
                     description = KindOrTypeMismatchException.CONDITION)
    @Nullable
    CEOUT checkForCounterexamples(long id, List<List<String>> testQueries) throws IOException;

}
