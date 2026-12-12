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
package de.learnlib.benchmarking.learner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.api.LearnerEndpoint;
import de.learnlib.benchmarking.api.StatisticsEndpoint;
import de.learnlib.benchmarking.dto.AcceptorResponseDTO;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.TransducerResponseDTO;
import de.learnlib.benchmarking.dto.experiment.input.LearnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import de.learnlib.benchmarking.exception.ExperimentNotFoundException;
import de.learnlib.benchmarking.exception.TypeMismatchException;
import de.learnlib.factory.option.EQOParams;
import de.learnlib.factory.option.EQOParams.RandomWpMethod;
import de.learnlib.factory.option.EQOParams.Samples;
import de.learnlib.factory.option.EQOracle;
import de.learnlib.factory.option.Format;
import de.learnlib.factory.option.Learner;
import de.learnlib.oracle.MembershipOracle;
import de.learnlib.query.Query;
import de.learnlib.util.Experiment;
import io.avaje.http.client.HttpException;
import io.avaje.jex.http.HttpStatus;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.automaton.concept.FiniteRepresentation;
import net.automatalib.exception.FormatException;
import net.automatalib.word.Word;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public abstract class AbstractLearnerTest<M extends FiniteRepresentation, P, A extends Alphabet<String>, EXPOUT extends ExperimentOutput> {

    private final Learner learner;
    private final String model;
    private final Format format;
    private final A alphabet;

    private StatisticsEndpoint statisticsEndpoint;
    private LearnerEndpoint<?, ?, P, EXPOUT> learnerEndpoint;
    private EXPOUT experiment;

    public AbstractLearnerTest(Learner learner, String model, Format format, A alphabet) {
        this.learner = learner;
        this.model = model;
        this.format = format;
        this.alphabet = alphabet;
    }

    /**
     * Re-provide parameters so that test name are properly names.
     *
     * @return the test parameters
     */
    @DataProvider(name = "params")
    public Object[][] params() {
        return new Object[][] {{this.learner}};
    }

    @BeforeClass // don't override in child
    public final void beforeAbstractClass() {
        this.statisticsEndpoint = ServerLifecycleListener.getClient().create(StatisticsEndpoint.class);
        this.learnerEndpoint = getLearnerEndpoint();
    }

    protected abstract LearnerEndpoint<?, ?, P, EXPOUT> getLearnerEndpoint();

    protected abstract EXPOUT createExperimentWithWrongType(EQOConfig config) throws IOException, FormatException;

    protected abstract EXPOUT createExperimentWithWrongKind(EQOConfig config) throws IOException, FormatException;

    protected abstract P getPayload(String model);

    protected abstract Experiment<M, String, ?> buildExperiment(EXPOUT experiment, Learner learner);

    protected abstract boolean checkEquivalence(M hypothesis, A inputs);

    @Test(dataProvider = "params")
    public void testExperimentWithWrongType(Learner learner) throws IOException, FormatException {
        var config = buildDummyConfig();
        var mismatchedExperiment = this.createExperimentWithWrongType(config);
        var e1 = Assert.expectThrows(HttpException.class,
                                     () -> learnerEndpoint.answerQueries(mismatchedExperiment.id(),
                                                                         Collections.singletonList(Collections.singletonList(
                                                                                 experiment.symbols()
                                                                                           .iterator()
                                                                                           .next()))));
        Assert.assertEquals(e1.statusCode(), HttpStatus.BAD_REQUEST_400.status());
        Assert.assertEquals(e1.bodyAsString(), TypeMismatchException.MSG);

        var e2 = Assert.expectThrows(HttpException.class,
                                     () -> learnerEndpoint.findCounterExample(mismatchedExperiment.id(),
                                                                              getPayload(model)));
        Assert.assertEquals(e2.statusCode(), HttpStatus.BAD_REQUEST_400.status());
        Assert.assertEquals(e2.bodyAsString(), TypeMismatchException.MSG);
    }

    @Test(dataProvider = "params")
    public void testExperimentWithWrongKind(Learner learner) throws IOException, FormatException {
        var config = buildDummyConfig();
        var mismatchedExperiment = this.createExperimentWithWrongKind(config);

        var e1 = Assert.expectThrows(HttpException.class,
                                     () -> learnerEndpoint.answerQueries(mismatchedExperiment.id(),
                                                                         Collections.singletonList(Collections.singletonList(
                                                                                 mismatchedExperiment.symbols()
                                                                                                     .iterator()
                                                                                                     .next()))));
        Assert.assertEquals(e1.statusCode(), HttpStatus.NOT_FOUND_404.status());
        Assert.assertEquals(e1.bodyAsString(), ExperimentNotFoundException.MSG);

        var e2 = Assert.expectThrows(HttpException.class,
                                     () -> learnerEndpoint.findCounterExample(mismatchedExperiment.id(),
                                                                              getPayload(model)));
        Assert.assertEquals(e2.statusCode(), HttpStatus.NOT_FOUND_404.status());
        Assert.assertEquals(e2.bodyAsString(), ExperimentNotFoundException.MSG);
    }

    @Test(dataProvider = "params")
    public void testCreateExperiment(Learner learner) throws IOException, FormatException {
        var config = buildLearningConfig();
        var experiment = learnerEndpoint.createExperiment(new LearnerExperimentInput(model, format, config));

        Assert.assertNotNull(experiment);
        Assert.assertEquals(new HashSet<>(experiment.symbols()), new HashSet<>(alphabet));
        Assert.assertTrue(experiment.id() > 0);

        this.experiment = experiment;
    }

    @Test(dependsOnMethods = "testCreateExperiment", dataProvider = "params")
    public void testRunExperiment(Learner learner) {
        var exp = buildExperiment(experiment, learner);

        exp.run();

        var hypothesis = exp.getFinalHypothesis();

        Assert.assertTrue(checkEquivalence(hypothesis, alphabet));
    }

    @Test(dependsOnMethods = "testRunExperiment", dataProvider = "params")
    public void testStatistics(Learner learner) {
        var statistics = statisticsEndpoint.getStatistics(experiment.id());

        Assert.assertNotNull(statistics);
        Assert.assertTrue(statistics.numberOfLearnerQueries() > 0);
        Assert.assertTrue(statistics.numberOfLearnerSymbols() > 0);
        Assert.assertTrue(statistics.numberOfTesterQueries() > 0);
        Assert.assertTrue(statistics.numberOfTesterSymbols() > 0);
    }

    protected EQOConfig buildLearningConfig() {
        var eqos = Collections.singletonList(EQOracle.RANDOM_WP);
        var eqoParams = new EQOParams();
        eqoParams.randomWpMethod = new RandomWpMethod();
        eqoParams.randomWpMethod.bound = 100;
        eqoParams.randomWpMethod.minimalSize = 3;
        eqoParams.randomWpMethod.rndLength = 2;
        eqoParams.randomWpMethod.seed = 0;

        return new EQOConfig(eqos, eqoParams);
    }

    protected EQOConfig buildDummyConfig() {
        var eqos = Collections.singletonList(EQOracle.SAMPLE);
        var eqoParams = new EQOParams();
        eqoParams.samples = new Samples();
        eqoParams.samples.samples = Collections.emptyList();
        eqoParams.samples.split = "";

        return new EQOConfig(eqos, eqoParams);
    }

    protected static class AccMQO implements MembershipOracle<String, Boolean> {

        private final LearnerEndpoint<List<Boolean>, AcceptorResponseDTO, ?, ?> endpoint;
        private final long experimentId;

        AccMQO(LearnerEndpoint<List<Boolean>, AcceptorResponseDTO, ?, ?> endpoint, long experimentId) {
            this.endpoint = endpoint;
            this.experimentId = experimentId;
        }

        @Override
        public void processQueries(Collection<? extends Query<String, Boolean>> collection) {

            final List<List<String>> queries = new ArrayList<>(collection.size());

            for (Query<String, Boolean> q : collection) {
                queries.add(q.getInput().asList());
            }

            final List<Boolean> results = endpoint.answerQueries(experimentId, queries);

            var qIter = collection.iterator();
            var rIter = results.iterator();

            while (qIter.hasNext() && rIter.hasNext()) {
                qIter.next().answer(rIter.next());
            }

            Assert.assertFalse(qIter.hasNext());
            Assert.assertFalse(rIter.hasNext());
        }
    }

    protected static class TransMQO implements MembershipOracle<String, Word<String>> {

        private final LearnerEndpoint<List<List<String>>, TransducerResponseDTO, ?, ?> endpoint;
        private final long experimentId;

        TransMQO(LearnerEndpoint<List<List<String>>, TransducerResponseDTO, ?, ?> endpoint, long experimentId) {
            this.endpoint = endpoint;
            this.experimentId = experimentId;
        }

        @Override
        public void processQueries(Collection<? extends Query<String, Word<String>>> collection) {

            final List<List<String>> queries = new ArrayList<>(collection.size());

            for (Query<String, Word<String>> q : collection) {
                queries.add(q.getInput().asList());
            }

            final List<List<String>> results = endpoint.answerQueries(experimentId, queries);

            var qIter = collection.iterator();
            var rIter = results.iterator();

            while (qIter.hasNext() && rIter.hasNext()) {
                var q = qIter.next();
                var r = rIter.next();
                var answer = r.subList(q.getPrefix().length(), r.size());
                q.answer(Word.fromList(answer));
            }

            Assert.assertFalse(qIter.hasNext());
            Assert.assertFalse(rIter.hasNext());
        }
    }
}
