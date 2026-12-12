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

import java.util.Collections;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.Util;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpointVPA;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.learner.VPALearnerTest;
import de.learnlib.factory.option.EQOParams.Samples;
import de.learnlib.factory.option.EQOracle;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import net.automatalib.serialization.json.model.OneSEVPASpecification;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Factory;

public class VPARunnerTest extends AbstractRunnerTest<OneSEVPASpecification> {

    @Factory(dataProvider = "configs")
    public VPARunnerTest(Learner learner, EQOracle oracle) {
        super(learner, oracle);
    }

    @DataProvider(name = "configs")
    public static Object[][] configs() {
        // only run for 1 EQ oracle which we override below
        return buildConfig(Util::isValidVPALearner, EQOracle.W::equals);
    }

    @Override
    protected Type getType() {
        return Type.VPA;
    }

    @Override
    protected String getModel() {
        return VPALearnerTest.MODEL;
    }

    @Override
    protected HypothesisEndpoint<OneSEVPASpecification> getHypothesisEndpoint() {
        return ServerLifecycleListener.getClient().create(HypothesisEndpointVPA.class);
    }

    @Override
    protected EQOConfig buildConfig(EQOracle oracle) {
        var config = super.buildConfig(oracle);
        var params = config.params();
        params.samples = new Samples();
        params.samples.samples = Collections.singletonList("F a F G c R R a R");
        params.samples.split = " ";

        return new EQOConfig(Collections.singletonList(EQOracle.SAMPLE), params);
    }
}
