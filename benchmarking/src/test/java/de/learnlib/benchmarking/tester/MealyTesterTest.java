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
import java.util.Collections;
import java.util.List;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.Util;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpointMealy;
import de.learnlib.benchmarking.api.LearnerEndpoint;
import de.learnlib.benchmarking.api.LearnerEndpointMealy;
import de.learnlib.benchmarking.api.TesterEndpointDFA;
import de.learnlib.benchmarking.api.TesterEndpointMealy;
import de.learnlib.benchmarking.dto.counterexample.TransducerCounterexampleOutput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import de.learnlib.benchmarking.learner.MealyLearnerTest;
import de.learnlib.factory.option.Learner;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.dot.DOTParsers;
import net.automatalib.serialization.json.model.MealySpecification;
import org.testng.Assert;

public class MealyTesterTest extends AbstractTesterTest<MealySpecification, TransducerCounterexampleOutput> {

    public MealyTesterTest() {
        super(MealyLearnerTest.MODEL, MealyLearnerTest.FORMAT, MealyLearnerTest.DATA.alphabet);
    }

    @Override
    protected TesterEndpointMealy getTesterEndpointModel() {
        return ServerLifecycleListener.provide(TesterEndpointMealy.class);
    }

    @Override
    protected TesterEndpointDFA getTesterEndpointOther() {
        return ServerLifecycleListener.provide(TesterEndpointDFA.class);
    }

    @Override
    protected LearnerEndpoint<?, TransducerCounterexampleOutput, ?, ? extends ExperimentOutput> getLearnerEndpoint() {
        return ServerLifecycleListener.provide(LearnerEndpointMealy.class);
    }

    @Override
    protected HypothesisEndpoint<MealySpecification> getHypothesisEndpoint() {
        return ServerLifecycleListener.provide(HypothesisEndpointMealy.class);
    }

    @Override
    protected boolean isValidLearner(Learner learner) {
        return Util.isValidMealyLearner(learner);
    }

    @Override
    protected MealySpecification getInitialHypothesis() throws IOException, FormatException {
        try (var is = MealyTesterTest.class.getResourceAsStream("/init_mealy.dot")) {
            Assert.assertNotNull(is);
            var data = DOTParsers.mealy().readModel(is);
            return MealySpecification.fromMealy(data.model, data.alphabet);
        }
    }

    @Override
    protected MealySpecification getFinalHypothesis() throws IOException, FormatException {
        try (var is = MealyTesterTest.class.getResourceAsStream("/final_mealy.dot")) {
            Assert.assertNotNull(is);
            var data = DOTParsers.mealy().readModel(is);
            return MealySpecification.fromMealy(data.model, data.alphabet);
        }
    }

    @Override
    protected List<List<String>> getNonCounterexamples() {
        return Arrays.asList(List.of("5ct?", "5ct?"), List.of("button?", "button?", "button?", "button?"));
    }

    @Override
    protected List<List<String>> getCounterexamples() {
        return Collections.singletonList(Arrays.asList("5ct?", "10ct?", "button?"));
    }

    @Override
    protected boolean testCounterexampleInput(TransducerCounterexampleOutput counterexample) {
        return getCounterexamples().contains(counterexample.input());
    }

    @Override
    protected boolean testCounterexampleOutput(TransducerCounterexampleOutput counterexample) {
        return counterexample.output().equals(Arrays.asList("-", "5ct!", "coffee!"));
    }

    @Override
    protected boolean testEquality(MealySpecification hyp, MealySpecification expected) {
        return hyp.equals(expected);
    }
}
