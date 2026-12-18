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
package de.learnlib.benchmarking.dto.counterexample;

import java.util.List;

import de.learnlib.query.DefaultQuery;
import io.avaje.jsonb.Json;
import org.checkerframework.checker.nullness.qual.NonNull;

/**
 * A counterexample description for a system with acceptor semantics.
 *
 * @param input
 *         the input sequence of the counterexample
 * @param output
 *         the system's output to the counterexample
 */
@Json
public record AcceptorCounterexampleOutput(@NonNull List<String> input, @NonNull Boolean output)
        implements CounterexampleOutput<Boolean> {

    public AcceptorCounterexampleOutput(DefaultQuery<String, Boolean> query) {
        this(query.getInput().asList(), query.getOutput());
    }
}
