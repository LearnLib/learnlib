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

import java.time.ZonedDateTime;

import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Lob;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuppressWarnings("PMD.ImmutableField") // required by JPA spec
public class DBTesterExperiment extends AbstractDBExperiment {

    @Lob
    @Setter
    private byte[] learnerState;

    @Enumerated(EnumType.STRING)
    private Learner learner;

    public DBTesterExperiment(Type type,
                              String model,
                              ZonedDateTime timestamp,
                              String alphabetAsJson,
                              Learner learner) {
        super(type, model, timestamp, alphabetAsJson, new DBStatistics());
        this.learner = learner;
    }

    @Override
    public Kind getKind() {
        return Kind.TESTER;
    }
}
