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
import io.avaje.http.api.Post;
import io.avaje.http.api.Produces;
import net.automatalib.exception.FormatException;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface LearnerEndpoint<MQOUT, CEOUT, SPEC, EXPOUT extends ExperimentOutput> {

    //<TAG>
    @Post("experiment")
    EXPOUT createExperiment(LearnerExperimentInput data) throws IOException, FormatException;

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
    MQOUT answerQueries(long id, List<List<String>> queries);

    /**
     * Submit a (tentative) hypothesis model to let the experiment runner search for counterexamples. This call blocks
     * until the equivalence oracle specified by your experiment configurations has reached a conclusion.
     *
     * @param id
     *         the experiment id
     * @param hypothesis
     *         the hypothesis (encoded in the .dot format)
     *
     * @return a counterexample to the provided hypothesis or {@code null} if no such counterexample can be found
     */
    //<TAG>
    @Post("/counterexample/{id}")
    @Produces(statusCode = HttpURLConnection.HTTP_OK)
    @Nullable CEOUT findCounterExample(long id, SPEC hypothesis);
}
