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
package de.learnlib.benchmarking.entity;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DBStatistics extends DBIdentified {

    private int numberOfLearnerQueries;

    private int numberOfLearnerSymbols;

    private int numberOfTesterQueries;

    private int numberOfTesterSymbols;

    private int numberOfCounterexamples;

    public void increaseNumberOfLearnerQueriesBy(int i) {
        this.numberOfLearnerQueries += i;
    }

    public void increaseNumberOfLearnerSymbolsBy(int i) {
        this.numberOfLearnerSymbols += i;
    }

    public void increaseNumberOfTesterQueriesBy(int i) {
        this.numberOfTesterQueries += i;
    }

    public void increaseNumberOfTesterSymbolsBy(int i) {
        this.numberOfTesterSymbols += i;
    }

    public void increaseNumberOfCounterexamplesBy(int i) {
        this.numberOfCounterexamples += i;
    }

}
