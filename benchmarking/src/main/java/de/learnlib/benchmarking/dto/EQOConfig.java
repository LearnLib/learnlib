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
package de.learnlib.benchmarking.dto;

import java.util.List;

import de.learnlib.factory.option.EQOParams;
import de.learnlib.factory.option.EQOracle;
import io.avaje.jsonb.Json;
import io.avaje.jsonb.Json.Import;
import org.checkerframework.checker.nullness.qual.NonNull;

/**
 * A configuration of equivalence oracles to use during counterexample search.
 *
 * @param oracles
 *         the list of oracles to include during counterexample search
 * @param params
 *         the parameters to use for the involved equivalence oracles
 */
@Json
@Import({EQOracle.class, EQOParams.class})
public record EQOConfig(@NonNull List<EQOracle> oracles, @NonNull EQOParams params) {}
