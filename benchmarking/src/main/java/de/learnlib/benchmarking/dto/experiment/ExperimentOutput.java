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
package de.learnlib.benchmarking.dto.experiment;

import java.time.ZonedDateTime;

import de.learnlib.benchmarking.entity.AbstractDBExperiment;
import de.learnlib.benchmarking.entity.Kind;
import de.learnlib.factory.option.Type;
import io.avaje.jsonb.Json;
import org.checkerframework.checker.nullness.qual.NonNull;

/**
 * A basic description of an experiment.
 *
 * @param id
 *         the experiment id
 * @param kind
 *         the kind of experiment
 * @param type
 *         the model type
 * @param model
 *         the identifier (path) of the model
 * @param timestamp
 *         the creation date of the experiment
 */
@Json
public record ExperimentOutput(@NonNull long id, @NonNull Kind kind, @NonNull Type type, @NonNull String model,
                               @NonNull ZonedDateTime timestamp) {

    public ExperimentOutput(AbstractDBExperiment experiment) {
        this(experiment.getId(),
             experiment.getKind(),
             experiment.getType(),
             experiment.getModel(),
             experiment.getTimestamp());
    }
}
