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
import de.learnlib.benchmarking.api.HypothesisEndpointDFA;
import de.learnlib.benchmarking.learner.DFALearnerTest;
import de.learnlib.factory.option.EQOracle;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import net.automatalib.serialization.json.model.DFASpecification;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Factory;

public class DFARunnerTest extends AbstractRunnerTest<DFASpecification> {

    @Factory(dataProvider = "configs")
    public DFARunnerTest(Learner learner, EQOracle oracle) {
        super(learner, oracle);
    }

    @DataProvider(name = "configs")
    public static Object[][] configs() {
        return buildConfig(Util::isValidDFALearner, Util::isValidDFAOracle);
    }

    @Override
    protected Type getType() {
        return Type.DFA;
    }

    @Override
    protected String getModel() {
        return DFALearnerTest.MODEL;
    }

    @Override
    protected HypothesisEndpoint<DFASpecification> getHypothesisEndpoint() {
        return ServerLifecycleListener.getClient().create(HypothesisEndpointDFA.class);
    }

}
