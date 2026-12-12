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

@Json
@Import({Learner.class, EQOConfig.class})
public record RunnerExperimentInput(Type type, String model, Format modelFormat, Learner learner, EQOConfig eqoConfig) {}
