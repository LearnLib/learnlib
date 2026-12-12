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

import de.learnlib.factory.option.Format;
import de.learnlib.factory.option.Type;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToOne;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class AbstractDBExperiment extends DBIdentified {

    @Enumerated(EnumType.STRING)
    private Type type;

    private String model;

    @Enumerated(EnumType.STRING)
    private Format modelFormat;

    private ZonedDateTime timestamp;

    private String alphabetAsJson;

    @OneToOne(cascade = CascadeType.ALL)
    private DBStatistics statistics;

    public abstract Kind getKind();

    public enum Kind {
        TESTER,
        LEARNER,
        RUNNER
    }

}
