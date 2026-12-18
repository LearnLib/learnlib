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

import de.learnlib.benchmarking.entity.DBStatistics;
import io.avaje.jsonb.Json;
import org.checkerframework.checker.nullness.qual.NonNull;

/**
 * An aggregation of statistical data.
 *
 * @param numberOfLearnerQueries
 *         the number of queries posed by the learner
 * @param numberOfLearnerSymbols
 *         the number of symbols involved in the learner queries
 * @param numberOfTesterQueries
 *         the number of queries posed by the tester
 * @param numberOfTesterSymbols
 *         the number of symbols involved in the tester queries
 * @param numberOfCounterexamples
 *         the number of successfully found counterexamples
 */
@Json
public record StatisticsOutput(@NonNull int numberOfLearnerQueries, @NonNull int numberOfLearnerSymbols,
                               @NonNull int numberOfTesterQueries, @NonNull int numberOfTesterSymbols,
                               @NonNull int numberOfCounterexamples) {

    public StatisticsOutput(DBStatistics statistics) {
        this(statistics.getNumberOfLearnerQueries(),
             statistics.getNumberOfLearnerSymbols(),
             statistics.getNumberOfTesterQueries(),
             statistics.getNumberOfTesterSymbols(),
             statistics.getNumberOfCounterexamples());
    }
}
