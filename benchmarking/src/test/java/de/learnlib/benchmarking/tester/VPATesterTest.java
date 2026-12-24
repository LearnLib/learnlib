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
import java.util.List;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.Util;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpointVPA;
import de.learnlib.benchmarking.api.LearnerEndpoint;
import de.learnlib.benchmarking.api.LearnerEndpointVPA;
import de.learnlib.benchmarking.api.TesterEndpointMealy;
import de.learnlib.benchmarking.api.TesterEndpointVPA;
import de.learnlib.benchmarking.dto.counterexample.AcceptorCounterexampleOutput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import de.learnlib.benchmarking.learner.VPALearnerTest;
import de.learnlib.factory.option.Learner;
import net.automatalib.alphabet.VPAlphabet;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.OneSEVPASerializationFactory;
import net.automatalib.serialization.json.model.OneSEVPASpecification;
import net.automatalib.util.automaton.vpa.OneSEVPAs;
import org.testng.Assert;

public class VPATesterTest extends AbstractTesterTest<OneSEVPASpecification, AcceptorCounterexampleOutput> {

    public VPATesterTest() {
        super(VPALearnerTest.MODEL, VPALearnerTest.FORMAT, VPALearnerTest.DATA.alphabet);
    }

    @Override
    protected TesterEndpointVPA getTesterEndpointModel() {
        return ServerLifecycleListener.provide(TesterEndpointVPA.class);
    }

    @Override
    protected TesterEndpointMealy getTesterEndpointOther() {
        return ServerLifecycleListener.provide(TesterEndpointMealy.class);
    }

    @Override
    protected LearnerEndpoint<?, AcceptorCounterexampleOutput, ?, ? extends ExperimentOutput> getLearnerEndpoint() {
        return ServerLifecycleListener.provide(LearnerEndpointVPA.class);
    }

    @Override
    protected HypothesisEndpoint<OneSEVPASpecification> getHypothesisEndpoint() {
        return ServerLifecycleListener.provide(HypothesisEndpointVPA.class);
    }

    @Override
    protected boolean isValidLearner(Learner learner) {
        return Util.isValidVPALearner(learner);
    }

    @Override
    protected OneSEVPASpecification getInitialHypothesis() throws IOException, FormatException {
        try (var is = VPATesterTest.class.getResourceAsStream("/init_vpa.json")) {
            Assert.assertNotNull(is);
            var data = OneSEVPASerializationFactory.getReader().readModel(is);
            return OneSEVPASpecification.fromOneSEVPA(data.model, data.alphabet);
        }
    }

    @Override
    protected OneSEVPASpecification getFinalHypothesis() throws IOException, FormatException {
        try (var is = VPATesterTest.class.getResourceAsStream("/final_vpa.json")) {
            Assert.assertNotNull(is);
            var data = OneSEVPASerializationFactory.getReader().readModel(is);
            return OneSEVPASpecification.fromOneSEVPA(data.model, data.alphabet);
        }
    }

    @Override
    protected List<List<String>> getNonCounterexamples() {
        return Arrays.asList(List.of("a", "R", "F"), Arrays.asList("F", "a", "R"));
    }

    @Override
    protected List<List<String>> getCounterexamples() {
        return Arrays.asList(Arrays.asList("a", "F", "R"),
                             Arrays.asList("F", "b", "a", "R"),
                             Arrays.asList("F", "a", "F", "R", "a", "R"),
                             Arrays.asList("F", "b", "F", "R", "b", "R"),
                             Arrays.asList("F", "G", "c", "G", "c", "R", "c", "R", "R"),
                             Arrays.asList("F", "G", "c", "G", "c", "R", "c", "G", "c", "R", "c", "R", "R"),
                             Arrays.asList("F", "G", "c", "R", "F", "R", "b", "R"));
    }

    @Override
    protected boolean testCounterexampleInput(AcceptorCounterexampleOutput counterexample) {
        return getCounterexamples().contains(counterexample.input());
    }

    @Override
    protected boolean testCounterexampleOutput(AcceptorCounterexampleOutput counterexample) {
        return counterexample.output().equals(VPALearnerTest.DATA.model.computeOutput(counterexample.input()));
    }

    @Override
    protected boolean testEquality(OneSEVPASpecification hyp, OneSEVPASpecification expected) {
        var hypData = hyp.toOneSEVPA();
        var refData = expected.toOneSEVPA();
        return hypData.alphabet.equals(refData.alphabet) &&
               OneSEVPAs.testEquivalence(hypData.model, refData.model, (VPAlphabet<String>) hypData.alphabet);
    }
}
