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
package de.learnlib.benchmarking.runner;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.Util;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpointNFA;
import de.learnlib.benchmarking.learner.NFALearnerTest;
import de.learnlib.factory.option.EQOracle;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import net.automatalib.serialization.json.model.NFASpecification;

public class NFARunnerTest extends AbstractRunnerTest<NFASpecification> {

    public NFARunnerTest() {
        super(NFALearnerTest.MODEL, NFALearnerTest.FORMAT);
    }

    @Override
    protected Type getType() {
        return Type.NFA;
    }

    @Override
    protected HypothesisEndpoint<NFASpecification> getHypothesisEndpoint() {
        return ServerLifecycleListener.provide(HypothesisEndpointNFA.class);
    }

    @Override
    protected boolean isValidLeaner(Learner learner) {
        return Util.isValidNFALearner(learner);
    }

    @Override
    protected boolean isValidOracle(EQOracle oracle) {
        return Util.isValidNFAOracle(oracle);
    }

}
