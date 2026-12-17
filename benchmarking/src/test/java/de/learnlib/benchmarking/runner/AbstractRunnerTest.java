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
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.function.Predicate;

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
import net.automatalib.exception.FormatException;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public abstract class AbstractRunnerTest<SPEC> {

    private final Learner learner;
    private final String model;
    private final Format format;
    private final EQOracle eqo;

    private StatisticsEndpoint statisticsEndpoint;
    private RunnerEndpoint runnerEndpoint;
    private HypothesisEndpoint<SPEC> hypothesisEndpoint;

    private long experimentId;

    protected AbstractRunnerTest(Learner learner, String model, Format format, EQOracle eqo) {
        this.learner = learner;
        this.model = model;
        this.format = format;
        this.eqo = eqo;
    }

    /**
     * Re-provide parameters so that test name are properly names.
     *
     * @return the test parameters
     */
    @DataProvider(name = "params")
    public Object[][] params() {
        return new Object[][] {{this.learner, this.eqo}};
    }

    @BeforeClass // don't override in child
    public final void beforeAbstractClass() {
        this.statisticsEndpoint = ServerLifecycleListener.provide(StatisticsEndpoint.class);
        this.runnerEndpoint = ServerLifecycleListener.provide(RunnerEndpoint.class);
        this.hypothesisEndpoint = getHypothesisEndpoint();
    }

    @Test(dataProvider = "params")
    public void testCreateExperiment(Learner learner, EQOracle eqo) throws IOException, InterruptedException {
        var config = buildConfig(eqo);

        this.experimentId =
                runnerEndpoint.createExperiment(new RunnerExperimentInput(getType(), model, format, learner, config));
        Assert.assertTrue(experimentId > 0);

        try {
            hypothesisEndpoint.getHypothesis(experimentId);
        } catch (HttpException e) { // experiment might not have finished, check response and test later
            Assert.assertEquals(e.statusCode(), ExperimentNotYetFinishedException.STATUS);
            Assert.assertEquals(e.bodyAsString(), ExperimentNotYetFinishedException.MSG);
        }
        try {
            var statistics = statisticsEndpoint.getStatistics(experimentId);
            testStatistics(statistics);
        } catch (HttpException e) { // experiment might not have finished, check response and test later
            Assert.assertEquals(e.statusCode(), ExperimentNotYetFinishedException.STATUS);
            Assert.assertEquals(e.bodyAsString(), ExperimentNotYetFinishedException.MSG);

            Thread.sleep(50);
        }
    }

    @Test(dependsOnMethods = "testCreateExperiment", dataProvider = "params")
    public void testStatistics(Learner learner, EQOracle eqo) {
        testStatistics(statisticsEndpoint.getStatistics(experimentId));
    }

    private void testStatistics(StatisticsOutput statistics) {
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

    @Test(dependsOnMethods = "testStatistics", dataProvider = "params")
    public void testEquivalence(Learner learner, EQOracle eqo) throws IOException, FormatException {
        final SPEC hypothesis = this.hypothesisEndpoint.getHypothesis(experimentId);
        Assert.assertNotNull(hypothesis);

        // just check that we don't throw exceptions because we cannot ensure correctness.
        this.hypothesisEndpoint.testEquivalence(experimentId, hypothesis);
    }

    @Test(dataProvider = "params")
    public void testCreationErrorCode(Learner learner, EQOracle eqo) {
        var config = buildConfig(eqo);
        var e = Assert.expectThrows(HttpException.class,
                                    () -> runnerEndpoint.createExperiment(new RunnerExperimentInput(getType(),
                                                                                                    "broken",
                                                                                                    format,
                                                                                                    learner,
                                                                                                    config)));

        Assert.assertEquals(e.statusCode(), ModelNotLoadableException.STATUS);
        Assert.assertTrue(e.bodyAsString().startsWith(ModelNotLoadableException.MSG));
    }

    protected abstract Type getType();

    protected abstract HypothesisEndpoint<SPEC> getHypothesisEndpoint();

    protected EQOConfig buildConfig(EQOracle oracle) {
        var eqos = Collections.singletonList(oracle);
        var eqoParams = new EQOParams();
        eqoParams.randomWpMethod.bound = 10000;
        eqoParams.randomWMethod.bound = 10000;

        return new EQOConfig(eqos, eqoParams);
    }

    protected static Object[][] buildConfig(Predicate<Learner> learnerPredicate, Predicate<EQOracle> oraclePredicate) {
        var result = new ArrayList<Object[]>();

        final var learners = Learner.values();
        final var oracles = EnumSet.of(EQOracle.RANDOM_W, EQOracle.RANDOM_WP, EQOracle.W, EQOracle.WP);

        for (Learner l : learners) {
            if (learnerPredicate.test(l)) {
                for (EQOracle eqo : oracles) {
                    if (oraclePredicate.test(eqo)) {
                        result.add(new Object[] {l, eqo});
                    }
                }
            }
        }
        return result.toArray(new Object[][] {});
    }
}
