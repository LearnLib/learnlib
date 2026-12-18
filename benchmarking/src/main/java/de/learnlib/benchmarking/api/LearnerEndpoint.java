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

import de.learnlib.benchmarking.dto.experiment.input.LearnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import de.learnlib.benchmarking.exception.ExperimentNotFoundException;
import de.learnlib.benchmarking.exception.KindOrTypeMismatchException;
import de.learnlib.benchmarking.exception.ModelNotLoadableException;
import io.avaje.http.api.OpenAPIResponse;
import io.avaje.http.api.Post;
import io.avaje.http.api.Produces;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Endpoint for learner-specific actions.
 *
 * @param <MQOUT>
 *         output type of membership queries
 * @param <CEOUT>
 *         output type of equivalence queries
 * @param <SPEC>
 *         specification type of hypotheses
 * @param <EXPOUT>
 *         output type of new experiments
 */
public interface LearnerEndpoint<MQOUT, CEOUT, SPEC, EXPOUT extends ExperimentOutput> {

    /**
     * Create a new experiment for testing a custom learner implementation.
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
    EXPOUT createExperiment(LearnerExperimentInput data) throws IOException;

    /**
     * Submit queries to be answered by the respective system under learning.
     *
     * @param id
     *         the experiment id
     * @param queries
     *         the list of queries to answer
     *
     * @return the (ordered) list of responses to the queries
     */
    //<TAG>
    @Post("/queries/{id}")
    @Produces(statusCode = HttpURLConnection.HTTP_OK)
    @OpenAPIResponse(responseCode = ExperimentNotFoundException.STATUS,
                     description = ExperimentNotFoundException.CONDITION)
    @OpenAPIResponse(responseCode = KindOrTypeMismatchException.STATUS,
                     description = KindOrTypeMismatchException.CONDITION)
    MQOUT answerQueries(long id, List<List<String>> queries);

    /**
     * Submit a (tentative) hypothesis model to let the experiment runner search for counterexamples. This call blocks
     * until the equivalence oracles specified by the experiment's configuration have reached a conclusion.
     *
     * @param id
     *         the experiment id
     * @param hypothesis
     *         the hypothesis
     *
     * @return a counterexample to the provided hypothesis or {@code null} (204) if no such counterexample can be found
     */
    //<TAG>
    @Post("/counterexample/{id}")
    @Produces(statusCode = HttpURLConnection.HTTP_OK)
    @OpenAPIResponse(responseCode = HttpURLConnection.HTTP_NO_CONTENT, description = "if no counterexample was found")
    @OpenAPIResponse(responseCode = ExperimentNotFoundException.STATUS,
                     description = ExperimentNotFoundException.CONDITION)
    @OpenAPIResponse(responseCode = KindOrTypeMismatchException.STATUS,
                     description = KindOrTypeMismatchException.CONDITION)
    @Nullable
    CEOUT findCounterExample(long id, SPEC hypothesis);
}
