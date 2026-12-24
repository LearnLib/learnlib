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
package de.learnlib.algorithm.observationpack.vpa;

import de.learnlib.algorithm.observationpack.vpa.hypothesis.DTree;
import de.learnlib.algorithm.observationpack.vpa.hypothesis.OneSEVPAHypothesis;

/**
 * Class that contains all data that represent the internal state of the {@link AbstractVPALearner} learner.
 *
 * @param <I>
 *         input symbol type
 */
public class OPLearnerState<I> {

    private final OneSEVPAHypothesis<I> hypothesis;
    private final DTree<I> discriminationTree;

    OPLearnerState(OneSEVPAHypothesis<I> hypothesis, DTree<I> discriminationTree) {

        this.hypothesis = hypothesis;
        this.discriminationTree = discriminationTree;
    }

    DTree<I> getDiscriminationTree() {
        return discriminationTree;
    }

    OneSEVPAHypothesis<I> getHypothesis() {
        return hypothesis;
    }
}
