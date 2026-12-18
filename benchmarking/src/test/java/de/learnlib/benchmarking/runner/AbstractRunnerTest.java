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

import java.io.IOException;
import java.util.Collections;
import java.util.EnumSet;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.RunnerEndpoint;
import de.learnlib.benchmarking.api.StatisticsEndpoint;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.StatisticsOutput;
import de.learnlib.benchmarking.dto.experiment.input.RunnerExperimentInput;
import de.learnlib.benchmarking.exception.ExperimentNotYetFinishedException;
import de.learnlib.benchmarking.exception.ModelNotLoadableException;
import de.learnlib.factory.option.EQOParams;
import de.learnlib.factory.option.EQOracle;
import de.learnlib.factory.option.Format;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import io.avaje.http.client.HttpException;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public abstract class AbstractRunnerTest<SPEC> {

    private final String model;
    private final Format format;

    private StatisticsEndpoint statisticsEndpoint;
    private RunnerEndpoint runnerEndpoint;
    private HypothesisEndpoint<SPEC> hypothesisEndpoint;

    protected AbstractRunnerTest(String model, Format format) {
        this.model = model;
        this.format = format;
    }

    @DataProvider(name = "params")
    public Object[][] params() {
        var learners = EnumSet.complementOf(EnumSet.of(Learner.ADT, Learner.L_SHARP));
        var oracles = EnumSet.of(EQOracle.RANDOM, EQOracle.RANDOM_W, EQOracle.RANDOM_WP, EQOracle.W, EQOracle.WP);

        var result = new Object[learners.size() * oracles.size()][];

        int idx = 0;
        for (Learner l : learners) {
            for (EQOracle o : oracles) {
                result[idx++] = new Object[] {l, o};
            }
        }

        return result;
    }

    @BeforeClass // don't override in child
    public final void beforeAbstractClass() {
        this.statisticsEndpoint = ServerLifecycleListener.provide(StatisticsEndpoint.class);
        this.runnerEndpoint = ServerLifecycleListener.provide(RunnerEndpoint.class);
        this.hypothesisEndpoint = getHypothesisEndpoint();
    }

    @Test(dataProvider = "params")
    public void testRunExperiment(Learner learner, EQOracle oracle) throws IOException {
        var config = buildConfig(oracle);
        var input = new RunnerExperimentInput(getType(), model, format, learner, config);

        if (isValidLeaner(learner) && isValidOracle(oracle)) {
            long experimentId = runnerEndpoint.createExperiment(input);
            Assert.assertTrue(experimentId > 0);

            // fetch results
            while (true) {
                try {
                    hypothesisEndpoint.getHypothesis(experimentId);
                } catch (HttpException e) { // experiment might not have finished, check response and test later
                    Assert.assertEquals(e.statusCode(), ExperimentNotYetFinishedException.STATUS);
                    Assert.assertEquals(e.bodyAsString(), ExperimentNotYetFinishedException.MSG);
                }
                try {
                    var statistics = statisticsEndpoint.getStatistics(experimentId);
                    testStatistics(statistics, learner);
                    break;
                } catch (HttpException e) { // experiment might not have finished, check response and test later
                    Assert.assertEquals(e.statusCode(), ExperimentNotYetFinishedException.STATUS);
                    Assert.assertEquals(e.bodyAsString(), ExperimentNotYetFinishedException.MSG);
                }
            }

            // check results
            final SPEC hypothesis = this.hypothesisEndpoint.getHypothesis(experimentId);
            Assert.assertNotNull(hypothesis);

            // just check that we don't throw exceptions because we cannot ensure correctness.
            this.hypothesisEndpoint.testEquivalence(experimentId, hypothesis);
        } else {
            var e = Assert.expectThrows(HttpException.class, () -> runnerEndpoint.createExperiment(input));
            Assert.assertEquals(e.statusCode(), ModelNotLoadableException.STATUS);
            // UnsupportedCombinationException has no fixed error message
            var response = e.bodyAsString();
            Assert.assertTrue(response.contains("does not support"), response);

        }
    }

    @Test
    public void testParseErrorCode() {
        var config = buildConfig(EQOracle.RANDOM_WP);
        var e = Assert.expectThrows(HttpException.class,
                                    () -> runnerEndpoint.createExperiment(new RunnerExperimentInput(getType(),
                                                                                                    "broken",
                                                                                                    format,
                                                                                                    Learner.TTT,
                                                                                                    config)));

        Assert.assertEquals(e.statusCode(), ModelNotLoadableException.STATUS);
        Assert.assertTrue(e.bodyAsString().startsWith(ModelNotLoadableException.MSG));
    }

    private void testStatistics(StatisticsOutput statistics, Learner learner) {
        Assert.assertNotNull(statistics);

        final String label = statistics.toString();

        Assert.assertTrue(statistics.numberOfLearnerQueries() > 0, label);
        Assert.assertTrue(statistics.numberOfLearnerSymbols() > 0, label);
        Assert.assertTrue(statistics.numberOfTesterQueries() > 0, label);
        Assert.assertTrue(statistics.numberOfTesterSymbols() > 0, label);

        // the greedy exploration of the two learners makes them require no counterexamples
        if (getType() == Type.MEALY && (learner == Learner.L_STAR || learner == Learner.DHC)) {
            Assert.assertEquals(statistics.numberOfCounterexamples(), 0, label);
        } else {
            Assert.assertTrue(statistics.numberOfCounterexamples() > 0, label);
        }
    }

    protected abstract Type getType();

    protected abstract HypothesisEndpoint<SPEC> getHypothesisEndpoint();

    protected abstract boolean isValidLeaner(Learner learner);

    protected abstract boolean isValidOracle(EQOracle oracle);

    protected EQOConfig buildConfig(EQOracle oracle) {
        var eqos = Collections.singletonList(oracle);
        var eqoParams = new EQOParams();
        eqoParams.randomWpMethod.bound = 1000;
        eqoParams.randomWMethod.bound = 1000;

        return new EQOConfig(eqos, eqoParams);
    }
}
