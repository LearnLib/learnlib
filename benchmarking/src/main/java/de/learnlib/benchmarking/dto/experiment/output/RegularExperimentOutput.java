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
package de.learnlib.benchmarking.dto.experiment.output;

import java.util.Collection;
import java.util.Collections;

import io.avaje.jsonb.Json;
import net.automatalib.serialization.json.model.input.RegularInputs;
import org.checkerframework.checker.nullness.qual.NonNull;

/**
 * A description of a new (regular) experiment.
 *
 * @param id
 *         the experiment id
 * @param alphabet
 *         the alphabet definition of the loaded model
 */
@Json
public record RegularExperimentOutput(@NonNull long id, @NonNull RegularInputs alphabet) implements ExperimentOutput {

    @Override
    public Collection<String> symbols() {
        return Collections.unmodifiableList(alphabet.symbols());
    }
}
