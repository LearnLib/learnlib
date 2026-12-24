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
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.LearnerEndpoint;
import de.learnlib.benchmarking.api.StatisticsEndpoint;
import de.learnlib.benchmarking.api.TesterEndpoint;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.experiment.input.LearnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.input.TesterExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import de.learnlib.benchmarking.exception.ExperimentNotFoundException;
import de.learnlib.benchmarking.exception.KindOrTypeMismatchException;
import de.learnlib.benchmarking.exception.ModelNotLoadableException;
import de.learnlib.benchmarking.exception.NoResumableLearnerException;
import de.learnlib.factory.option.EQOParams;
import de.learnlib.factory.option.Format;
import de.learnlib.factory.option.Learner;
import io.avaje.http.client.HttpException;
import net.automatalib.exception.FormatException;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public abstract class AbstractTesterTest<SPEC, CEOUT> {

    private final String model;
    private final Format format;
    private final Collection<String> inputs;

    private StatisticsEndpoint statisticsEndpoint;

    private TesterEndpoint<CEOUT, ?> testerEndpointModel;
    private TesterEndpoint<?, ?> testerEndpointOther;
    private LearnerEndpoint<?, CEOUT, ?, ?> learnerEndpoint;
    private HypothesisEndpoint<SPEC> hypothesisEndpoint;

    private ExperimentOutput experiment;

    public AbstractTesterTest(String model, Format format, Collection<String> inputs) {
        this.model = model;
        this.format = format;
        this.inputs = inputs;
    }

    @BeforeClass // don't override in child
    public final void beforeAbstractClass() {
        this.statisticsEndpoint = ServerLifecycleListener.provide(StatisticsEndpoint.class);

        this.testerEndpointModel = getTesterEndpointModel();
        this.testerEndpointOther = getTesterEndpointOther();
        this.learnerEndpoint = getLearnerEndpoint();
        this.hypothesisEndpoint = getHypothesisEndpoint();
    }

    @DataProvider(name = "learners")
    public Object[] learners() {
        return Stream.of(Learner.values()).filter(this::isValidLearner).toArray();
    }

    protected abstract TesterEndpoint<CEOUT, ?> getTesterEndpointModel();

    protected abstract TesterEndpoint<?, ?> getTesterEndpointOther();

    protected abstract LearnerEndpoint<?, CEOUT, ?, ?> getLearnerEndpoint();

    protected abstract HypothesisEndpoint<SPEC> getHypothesisEndpoint();

    protected abstract boolean isValidLearner(Learner learner);

    protected abstract SPEC getInitialHypothesis() throws IOException, FormatException;

    protected abstract SPEC getFinalHypothesis() throws IOException, FormatException;

    protected abstract List<List<String>> getNonCounterexamples();

    protected abstract List<List<String>> getCounterexamples();

    protected abstract boolean testCounterexampleInput(CEOUT counterexample);

    protected abstract boolean testCounterexampleOutput(CEOUT counterexample);

    protected abstract boolean testEquality(SPEC hyp, SPEC expected);

    @Test
    public void testCreateExperiment() throws IOException {
        var experiment = testerEndpointModel.createExperiment(new TesterExperimentInput(model, format, Learner.TTT));

        Assert.assertNotNull(experiment);
        Assert.assertEquals(new HashSet<>(experiment.symbols()), new HashSet<>(inputs));
        Assert.assertTrue(experiment.id() > 0);

        this.experiment = experiment;
    }

    @Test(dependsOnMethods = "testCreateExperiment")
    public void testTypeMismatch() {
        var e2 = Assert.expectThrows(HttpException.class,
                                     () -> testerEndpointOther.checkForCounterexamples(experiment.id(),
                                                                                       Collections.emptyList()));
        Assert.assertEquals(e2.statusCode(), KindOrTypeMismatchException.STATUS);
        Assert.assertEquals(e2.bodyAsString(), KindOrTypeMismatchException.MSG);
    }

    @Test(dependsOnMethods = "testCreateExperiment")
    public void testKindMismatch() throws IOException {
        var learnerExperiment = learnerEndpoint.createExperiment(new LearnerExperimentInput(model,
                                                                                            format,
                                                                                            new EQOConfig(Collections.emptyList(),
                                                                                                          new EQOParams())));

        var e1 = Assert.expectThrows(HttpException.class,
                                     () -> hypothesisEndpoint.getHypothesis(learnerExperiment.id()));
        Assert.assertEquals(e1.statusCode(), KindOrTypeMismatchException.STATUS);
        Assert.assertEquals(e1.bodyAsString(), KindOrTypeMismatchException.MSG);

        var e2 = Assert.expectThrows(HttpException.class,
                                     () -> testerEndpointOther.checkForCounterexamples(learnerExperiment.id(),
                                                                                       Collections.emptyList()));
        Assert.assertEquals(e2.statusCode(), ExperimentNotFoundException.STATUS);
        Assert.assertEquals(e2.bodyAsString(), ExperimentNotFoundException.MSG);
    }

    @Test(dependsOnMethods = "testCreateExperiment")
    public void testFetchInitialHypothesis() throws IOException, FormatException {
        final var hypothesis = hypothesisEndpoint.getHypothesis(experiment.id());

        Assert.assertNotNull(hypothesis);
        Assert.assertTrue(testEquality(hypothesis, getInitialHypothesis()));

        final var statistics = statisticsEndpoint.getStatistics(experiment.id());

        Assert.assertTrue(statistics.numberOfLearnerQueries() > 0);
        Assert.assertTrue(statistics.numberOfLearnerSymbols() > 0);
        Assert.assertEquals(statistics.numberOfTesterQueries(), 0);
        Assert.assertEquals(statistics.numberOfTesterSymbols(), 0);
        Assert.assertEquals(statistics.numberOfCounterexamples(), 0);
    }

    @Test(dependsOnMethods = "testFetchInitialHypothesis")
    public void testInitialEquivalence() throws IOException, FormatException {
        Assert.assertFalse(hypothesisEndpoint.testEquivalence(experiment.id(), getInitialHypothesis()));
    }

    @Test(dependsOnMethods = "testInitialEquivalence")
    public void testPostQueries() throws IOException, FormatException {

        var statistics = statisticsEndpoint.getStatistics(experiment.id());

        final var oldLearnerQueries = statistics.numberOfLearnerQueries();
        final var oldLearnerSymbols = statistics.numberOfLearnerSymbols();

        var nonCEs = getNonCounterexamples();
        var newNumberOfTesterQueries = 0;
        var newNumberOfTesterSymbols = 0;

        for (List<String> nonCE : nonCEs) {
            newNumberOfTesterQueries++;
            newNumberOfTesterSymbols += nonCE.size();
        }

        var counterexample = testerEndpointModel.checkForCounterexamples(experiment.id(), nonCEs);

        Assert.assertNull(counterexample);

        statistics = statisticsEndpoint.getStatistics(experiment.id());

        Assert.assertEquals(statistics.numberOfLearnerQueries(), oldLearnerQueries);
        Assert.assertEquals(statistics.numberOfLearnerSymbols(), oldLearnerSymbols);
        Assert.assertEquals(statistics.numberOfTesterQueries(), newNumberOfTesterQueries);
        Assert.assertEquals(statistics.numberOfTesterSymbols(), newNumberOfTesterSymbols);
        Assert.assertEquals(statistics.numberOfCounterexamples(), 0);

        final var ces = getCounterexamples();
        final var nonCE1 = nonCEs.getFirst();
        final var nonCE2 = nonCEs.getLast();
        for (List<String> ce : ces) {
            counterexample =
                    testerEndpointModel.checkForCounterexamples(experiment.id(), Arrays.asList(nonCE1, ce, nonCE2));

            Assert.assertNotNull(counterexample, ce.toString());
            Assert.assertTrue(testCounterexampleInput(counterexample), counterexample.toString());
            Assert.assertTrue(testCounterexampleOutput(counterexample), counterexample.toString());

            newNumberOfTesterQueries += 2;
            newNumberOfTesterSymbols += nonCE1.size() + ce.size();
        }

        // query hyp here, so that refinement has finished and stats have been committed.
        final var hypothesis = hypothesisEndpoint.getHypothesis(experiment.id());

        Assert.assertNotNull(hypothesis);
        Assert.assertTrue(testEquality(hypothesis, getFinalHypothesis()));

        statistics = statisticsEndpoint.getStatistics(experiment.id());

        Assert.assertTrue(statistics.numberOfLearnerQueries() > oldLearnerQueries);
        Assert.assertTrue(statistics.numberOfLearnerSymbols() > oldLearnerSymbols);
        Assert.assertEquals(statistics.numberOfTesterQueries(), newNumberOfTesterQueries);
        Assert.assertEquals(statistics.numberOfTesterSymbols(), newNumberOfTesterSymbols);
        Assert.assertEquals(statistics.numberOfCounterexamples(), ces.size());
    }

    @Test(dependsOnMethods = "testPostQueries")
    public void testFinalEquivalence() throws IOException, FormatException {
        Assert.assertTrue(hypothesisEndpoint.testEquivalence(experiment.id(), getFinalHypothesis()));
    }

    @Test
    public void testParseErrorCode() {
        var e = Assert.expectThrows(HttpException.class,
                                    () -> testerEndpointModel.createExperiment(new TesterExperimentInput("broken",
                                                                                                         format,
                                                                                                         Learner.TTT)));

        Assert.assertEquals(e.statusCode(), ModelNotLoadableException.STATUS);
        Assert.assertTrue(e.bodyAsString().startsWith(ModelNotLoadableException.MSG));
    }

    @Test(dataProvider = "learners")
    public void testValidConfigurations(Learner learner) throws IOException {

        if (learner == Learner.SPARSE) {
            var e = Assert.expectThrows(HttpException.class,
                                        () -> testerEndpointModel.createExperiment(new TesterExperimentInput(model,
                                                                                                             format,
                                                                                                             learner)));
            Assert.assertEquals(e.statusCode(), NoResumableLearnerException.STATUS);
            Assert.assertTrue(e.bodyAsString().endsWith(NoResumableLearnerException.MSG));
        } else if (isValidLearner(learner)) {
            var exp = testerEndpointModel.createExperiment(new TesterExperimentInput(model, format, learner));
            Assert.assertNotNull(exp);
            Assert.assertTrue(exp.id() > 0);

            var hypothesis = hypothesisEndpoint.getHypothesis(experiment.id());
            Assert.assertNotNull(hypothesis);
        } else {
            var e = Assert.expectThrows(HttpException.class,
                                        () -> testerEndpointModel.createExperiment(new TesterExperimentInput(model,
                                                                                                             format,
                                                                                                             learner)));
            Assert.assertEquals(e.statusCode(), KindOrTypeMismatchException.STATUS);
            // UnsupportedCombinationException has no fixed error message
            var response = e.bodyAsString();
            Assert.assertTrue(response.contains("does not support"), response);
        }
    }
}
