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
package de.learnlib.benchmarking.tester;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpointDFA;
import de.learnlib.benchmarking.api.LearnerEndpoint;
import de.learnlib.benchmarking.api.LearnerEndpointDFA;
import de.learnlib.benchmarking.api.TesterEndpointDFA;
import de.learnlib.benchmarking.api.TesterEndpointMealy;
import de.learnlib.benchmarking.dto.AcceptorCounterexampleOutput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import de.learnlib.benchmarking.learner.DFALearnerTest;
import de.learnlib.factory.option.Format;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.dot.DOTParsers;
import net.automatalib.serialization.json.model.DFASpecification;
import org.testng.Assert;

public class DFATesterTest extends AbstractTesterTest<DFASpecification, AcceptorCounterexampleOutput> {

    @Override
    protected TesterEndpointDFA getTesterEndpointModel() {
        return ServerLifecycleListener.provide(TesterEndpointDFA.class);
    }

    @Override
    protected TesterEndpointMealy getTesterEndpointOther() {
        return ServerLifecycleListener.provide(TesterEndpointMealy.class);
    }

    @Override
    protected LearnerEndpoint<?, AcceptorCounterexampleOutput, ?, ? extends ExperimentOutput> getLearnerEndpoint() {
        return ServerLifecycleListener.provide(LearnerEndpointDFA.class);
    }

    @Override
    protected HypothesisEndpoint<DFASpecification> getHypothesisEndpoint() {
        return ServerLifecycleListener.provide(HypothesisEndpointDFA.class);
    }

    @Override
    protected String getModel() {
        return DFALearnerTest.MODEL;
    }

    @Override
    protected Format getFormat() {
        return DFALearnerTest.FORMAT;
    }

    @Override
    protected Collection<String> getInputs() {
        return DFALearnerTest.DATA.alphabet;
    }

    @Override
    protected DFASpecification getInitialHypothesis() throws IOException, FormatException {
        try (var is = DFATesterTest.class.getResourceAsStream("/init_dfa.dot")) {
            Assert.assertNotNull(is);
            var data = DOTParsers.dfa().readModel(is);
            return DFASpecification.fromDFA(data.model, data.alphabet);
        }
    }

    @Override
    protected DFASpecification getFinalHypothesis() throws IOException, FormatException {
        try (var is = DFATesterTest.class.getResourceAsStream("/final_dfa.dot")) {
            Assert.assertNotNull(is);
            var data = DOTParsers.dfa().readModel(is);
            return DFASpecification.fromDFA(data.model, data.alphabet);
        }
    }

    @Override
    protected List<List<String>> getNonCounterexamples() {
        return Arrays.asList(List.of("0", "1", "1", "1"), List.of("0", "1", "1", "1", "1"));
    }

    @Override
    protected List<String> getCounterexample() {
        return Arrays.asList("0", "1", "0", "1");
    }

    @Override
    protected boolean testCounterexampleInput(AcceptorCounterexampleOutput counterexample) {
        return counterexample.input().equals(getCounterexample());
    }

    @Override
    protected boolean testCounterexampleOutput(AcceptorCounterexampleOutput counterexample) {
        return counterexample.output();
    }
}
