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
import java.util.List;
import java.util.concurrent.ExecutionException;

import de.learnlib.benchmarking.dto.experiment.input.TesterExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import io.avaje.http.api.Post;
import net.automatalib.exception.FormatException;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface TesterEndpoint<CEOUT, EXPOUT extends ExperimentOutput> {

    //<TAG>
    @Post("experiment")
    EXPOUT createExperiment(TesterExperimentInput data) throws IOException, FormatException;

    /**
     * Checks whether the provided test queries expose a counterexample between the current hypothesis and the SUL of
     * the given experiment. In case a counterexample is found, this call blocks until the subsequent hypothesis
     * refinement has finished. This means that after this call returns, a fresh hypothesis can be directly obtained.
     * Only test queries up until a counterexample has been found will be counted towards the experiment statistics.
     *
     * @param id
     *         the experiment id
     * @param testQueries
     *         the queries to check
     *
     * @return the test query (including the SUL's response) if a counterexample has been found, {@code null} otherwise
     */
    //<TAG>
    @Post("/counterexample/{id}")
    @Nullable
    CEOUT checkForCounterexamples(long id, List<List<String>> testQueries)
            throws ExecutionException, InterruptedException, IOException, FormatException;

}
