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

import de.learnlib.benchmarking.dto.experiment.input.RunnerExperimentInput;
import io.avaje.http.api.OpenAPIResponse;
import io.avaje.http.api.Path;
import io.avaje.http.api.Post;
import io.swagger.v3.oas.annotations.tags.Tag;
import net.automatalib.exception.FormatException;

/**
 * Endpoint for runner-specific actions.
 */
@Path("run")
@SuppressWarnings("PMD.ImplicitFunctionalInterface") // cannot be functional due to generated subclasses
public interface RunnerEndpoint {

    /**
     * Create a new runner experiment and run the learning process asynchronously in the background.
     *
     * @param data
     *         the parameters of the experiment
     *
     * @return the id of the experiment for fetching the results later on
     *
     * @throws IOException
     *         if reading the specified model fails
     * @throws FormatException
     *         if reading the specified  model fails
     */
    @Post
    @Tag(name = "misc")
    @OpenAPIResponse(responseCode = HttpURLConnection.HTTP_BAD_REQUEST,
                     description = "if the specified model cannot be read")
    long createExperiment(RunnerExperimentInput data) throws IOException, FormatException;
}
