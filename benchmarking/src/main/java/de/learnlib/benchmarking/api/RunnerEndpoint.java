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

import de.learnlib.benchmarking.dto.experiment.input.RunnerExperimentInput;
import io.avaje.http.api.Path;
import io.avaje.http.api.Post;
import io.swagger.v3.oas.annotations.tags.Tag;
import net.automatalib.exception.FormatException;

/**
 * The endpoint for all experiment related requests.
 */
@Path("run")
@SuppressWarnings("PMD.ImplicitFunctionalInterface") // cannot be functional due to generated subclasses
public interface RunnerEndpoint {

    @Post
    @Tag(name = "misc")
    long createExperiment(RunnerExperimentInput data) throws IOException, FormatException;
}
