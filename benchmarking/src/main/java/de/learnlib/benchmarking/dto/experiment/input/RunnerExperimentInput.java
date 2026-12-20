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
package de.learnlib.benchmarking.dto.experiment.input;

import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.factory.option.Format;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import io.avaje.jsonb.Json;
import io.avaje.jsonb.Json.Import;
import org.checkerframework.checker.nullness.qual.NonNull;

/**
 * Input parameters of a new runner experiment.
 *
 * @param type
 *         the model type
 * @param model
 *         the identifier (path) of the model to load
 * @param format
 *         the format of the model
 * @param learner
 *         the learner to use during learning
 * @param config
 *         the configuration of equivalence oracles to use during counterexample search
 */
@Json
@Import(EQOConfig.class)
public record RunnerExperimentInput(@NonNull Type type, @NonNull String model, @NonNull Format format,
                                    @NonNull Learner learner, @NonNull EQOConfig config) {}
