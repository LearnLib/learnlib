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
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.api.LearnerEndpoint;
import de.learnlib.benchmarking.api.StatisticsEndpoint;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.counterexample.AcceptorCounterexampleOutput;
import de.learnlib.benchmarking.dto.counterexample.CounterexampleOutput;
import de.learnlib.benchmarking.dto.counterexample.TransducerCounterexampleOutput;
import de.learnlib.benchmarking.dto.experiment.input.LearnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import de.learnlib.benchmarking.exception.ExperimentNotFoundException;
import de.learnlib.benchmarking.exception.KindOrTypeMismatchException;
import de.learnlib.benchmarking.exception.ModelNotLoadableException;
import de.learnlib.factory.option.EQOParams;
import de.learnlib.factory.option.EQOracle;
import de.learnlib.factory.option.Format;
import de.learnlib.factory.option.Learner;
import de.learnlib.oracle.EquivalenceOracle;
import de.learnlib.oracle.MembershipOracle;
import de.learnlib.query.DefaultQuery;
import de.learnlib.query.Query;
import de.learnlib.util.Experiment;
import io.avaje.http.client.HttpException;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.automaton.concept.FiniteRepresentation;
import net.automatalib.automaton.concept.Output;
import net.automatalib.word.Word;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public abstract class AbstractLearnerTest<M extends FiniteRepresentation, D, P, A extends Alphabet<String>, EXPOUT extends ExperimentOutput> {

    private final String model;
    private final Format format;
    private final A alphabet;

    private StatisticsEndpoint statisticsEndpoint;
    private LearnerEndpoint<?, ?, P, EXPOUT> learnerEndpoint;

    public AbstractLearnerTest(String model, Format format, A alphabet) {
        this.model = model;
        this.format = format;
        this.alphabet = alphabet;
    }

    @DataProvider(name = "learners")
    public Object[] learners() {
        return Stream.of(Learner.values()).filter(this::isValidLearner).toArray();
    }

    @DataProvider(name = "eqos")
    public Object[] eqos() {
        var result = EnumSet.allOf(EQOracle.class);
        result.remove(EQOracle.CLI);
        return result.toArray();
    }

    @BeforeClass // don't override in child
    public final void beforeAbstractClass() {
        this.statisticsEndpoint = ServerLifecycleListener.provide(StatisticsEndpoint.class);
        this.learnerEndpoint = getLearnerEndpoint();
    }

    protected abstract LearnerEndpoint<?, ?, P, EXPOUT> getLearnerEndpoint();

    protected abstract EXPOUT createExperimentWithWrongType(EQOConfig config) throws IOException;

    protected abstract EXPOUT createExperimentWithWrongKind(EQOConfig config) throws IOException;

    protected abstract boolean isValidLearner(Learner learner);

    protected abstract boolean isValidOracle(EQOracle oracle);

    protected abstract P getPayload(String model);

    protected abstract CountingMQO<String, D> buildMQO(EXPOUT experiment);

    protected abstract CountingEQO<M, String, D> buildEQO(EXPOUT experiment);

    protected abstract Experiment<M, String, ?> buildExperiment(EXPOUT experiment,
                                                                Learner learner,
                                                                MembershipOracle<String, D> mqo,
                                                                EquivalenceOracle<M, String, D> eqo);

    protected abstract boolean checkEquivalence(M hypothesis, A inputs);

    @Test
    public void testExperimentWithWrongType() throws IOException {
        var config = buildDummyConfig();
        var mismatchedExperiment = this.createExperimentWithWrongType(config);
        var e1 = Assert.expectThrows(HttpException.class,
                                     () -> learnerEndpoint.answerQueries(mismatchedExperiment.id(),
                                                                         Collections.emptyList()));
        Assert.assertEquals(e1.statusCode(), KindOrTypeMismatchException.STATUS);
        Assert.assertEquals(e1.bodyAsString(), KindOrTypeMismatchException.MSG);

        var e2 = Assert.expectThrows(HttpException.class,
                                     () -> learnerEndpoint.findCounterExample(mismatchedExperiment.id(),
                                                                              getPayload(model)));
        Assert.assertEquals(e2.statusCode(), KindOrTypeMismatchException.STATUS);
        Assert.assertEquals(e2.bodyAsString(), KindOrTypeMismatchException.MSG);
    }

    @Test
    public void testExperimentWithWrongKind() throws IOException {
        var config = buildDummyConfig();
        var mismatchedExperiment = this.createExperimentWithWrongKind(config);

        var e1 = Assert.expectThrows(HttpException.class,
                                     () -> learnerEndpoint.answerQueries(mismatchedExperiment.id(),
                                                                         Collections.singletonList(Collections.singletonList(
                                                                                 mismatchedExperiment.symbols()
                                                                                                     .iterator()
                                                                                                     .next()))));
        Assert.assertEquals(e1.statusCode(), ExperimentNotFoundException.STATUS);
        Assert.assertEquals(e1.bodyAsString(), ExperimentNotFoundException.MSG);

        var e2 = Assert.expectThrows(HttpException.class,
                                     () -> learnerEndpoint.findCounterExample(mismatchedExperiment.id(),
                                                                              getPayload(model)));
        Assert.assertEquals(e2.statusCode(), ExperimentNotFoundException.STATUS);
        Assert.assertEquals(e2.bodyAsString(), ExperimentNotFoundException.MSG);
    }

    @Test(dataProvider = "learners")
    public void testRunExperiment(Learner learner) throws IOException {
        var config = buildLearningConfig();
        var input = new LearnerExperimentInput(model, format, config);

        var experiment = learnerEndpoint.createExperiment(input);

        Assert.assertNotNull(experiment);
        Assert.assertEquals(new HashSet<>(experiment.symbols()), new HashSet<>(alphabet));
        Assert.assertTrue(experiment.id() > 0);

        var mqo = buildMQO(experiment);
        var eqo = buildEQO(experiment);
        var exp = buildExperiment(experiment, learner, mqo, eqo);

        exp.run();

        var hypothesis = exp.getFinalHypothesis();

        Assert.assertTrue(checkEquivalence(hypothesis, alphabet));

        var statistics = statisticsEndpoint.getStatistics(experiment.id());

        Assert.assertNotNull(statistics);
        Assert.assertEquals(statistics.numberOfLearnerQueries(), mqo.numberOfQueries());
        Assert.assertEquals(statistics.numberOfLearnerSymbols(), mqo.numberOfSymbols());
        Assert.assertTrue(statistics.numberOfTesterQueries() > 0);
        Assert.assertTrue(statistics.numberOfTesterSymbols() > 0);
        Assert.assertEquals(statistics.numberOfCounterexamples(), eqo.numberOfCounterexamples());
    }

    @Test(dataProvider = "eqos")
    public void testEquivalenceOracles(EQOracle oracle) throws IOException {
        var config = new EQOConfig(Collections.singletonList(oracle), new EQOParams());
        var input = new LearnerExperimentInput(model, format, config);

        if (isValidOracle(oracle)) {
            learnerEndpoint.createExperiment(input);
        } else {
            var e = Assert.expectThrows(HttpException.class, () -> learnerEndpoint.createExperiment(input));
            Assert.assertEquals(e.statusCode(), KindOrTypeMismatchException.STATUS);
            // UnsupportedCombinationException has no fixed error message
            Assert.assertTrue(e.bodyAsString().contains(oracle.toString()));
        }
    }

    @Test
    public void testParseErrorCode() {
        var config = buildDummyConfig();
        var e = Assert.expectThrows(HttpException.class,
                                    () -> learnerEndpoint.createExperiment(new LearnerExperimentInput("broken",
                                                                                                      format,
                                                                                                      config)));
        Assert.assertEquals(e.statusCode(), ModelNotLoadableException.STATUS);
        Assert.assertTrue(e.bodyAsString().startsWith(ModelNotLoadableException.MSG));
    }

    protected EQOConfig buildLearningConfig() {
        return new EQOConfig(Collections.singletonList(EQOracle.RANDOM_WP), new EQOParams());
    }

    protected EQOConfig buildDummyConfig() {
        return new EQOConfig(Collections.singletonList(EQOracle.SAMPLE), new EQOParams());
    }

    protected interface CountingMQO<I, D> extends MembershipOracle<I, D> {

        int numberOfQueries();

        int numberOfSymbols();

    }

    protected static class AccMQO implements MembershipOracle<String, Boolean>, CountingMQO<String, Boolean> {

        private final LearnerEndpoint<List<Boolean>, AcceptorCounterexampleOutput, ?, ?> endpoint;
        private final long experimentId;

        private int numQueries;
        private int numSymbols;

        AccMQO(LearnerEndpoint<List<Boolean>, AcceptorCounterexampleOutput, ?, ?> endpoint, long experimentId) {
            this.endpoint = endpoint;
            this.experimentId = experimentId;
        }

        @Override
        public void processQueries(Collection<? extends Query<String, Boolean>> collection) {

            final List<List<String>> queries = new ArrayList<>(collection.size());
            numQueries += collection.size();

            for (Query<String, Boolean> q : collection) {
                numSymbols += q.length();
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

        @Override
        public int numberOfQueries() {
            return numQueries;
        }

        @Override
        public int numberOfSymbols() {
            return numSymbols;
        }
    }

    protected static class TransMQO
            implements MembershipOracle<String, Word<String>>, CountingMQO<String, Word<String>> {

        private final LearnerEndpoint<List<List<String>>, TransducerCounterexampleOutput, ?, ?> endpoint;
        private final long experimentId;

        private int numQueries;
        private int numSymbols;

        TransMQO(LearnerEndpoint<List<List<String>>, TransducerCounterexampleOutput, ?, ?> endpoint,
                 long experimentId) {
            this.endpoint = endpoint;
            this.experimentId = experimentId;
        }

        @Override
        public void processQueries(Collection<? extends Query<String, Word<String>>> collection) {

            final List<List<String>> queries = new ArrayList<>(collection.size());
            numQueries += collection.size();

            for (Query<String, Word<String>> q : collection) {
                numSymbols += q.length();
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

        @Override
        public int numberOfQueries() {
            return numQueries;
        }

        @Override
        public int numberOfSymbols() {
            return numSymbols;
        }
    }

    protected interface CountingEQO<M, I, D> extends EquivalenceOracle<M, I, D> {

        int numberOfCounterexamples();

    }

    protected abstract static class AbstractAccEQO<M extends Output<String, Boolean>, SPEC>
            implements EquivalenceOracle<M, String, Boolean>, CountingEQO<M, String, Boolean> {

        private final LearnerEndpoint<?, ? extends CounterexampleOutput<Boolean>, SPEC, ?> endpoint;
        private final long experimentId;

        private int numCEs;

        protected AbstractAccEQO(LearnerEndpoint<?, ? extends CounterexampleOutput<Boolean>, SPEC, ?> endpoint,
                                 long experiment) {
            this.endpoint = endpoint;
            this.experimentId = experiment;
        }

        @Override
        public @Nullable DefaultQuery<String, Boolean> findCounterExample(M hypothesis,
                                                                          Collection<? extends String> collection) {
            var response = endpoint.findCounterExample(experimentId, toSpec(hypothesis, collection));
            if (response == null) {
                return null;
            } else {
                Assert.assertNotEquals(response.output(), hypothesis.computeOutput(response.input()));
                numCEs++;
                return new DefaultQuery<>(Word.fromList(response.input()), response.output());
            }
        }

        @Override
        public int numberOfCounterexamples() {
            return numCEs;
        }

        protected abstract SPEC toSpec(M hypothesis, Collection<? extends String> inputs);
    }

    protected abstract static class AbstractTransEQO<M extends Output<String, Word<O>>, O, SPEC>
            implements EquivalenceOracle<M, String, Word<O>>, CountingEQO<M, String, Word<O>> {

        private final LearnerEndpoint<?, ? extends CounterexampleOutput<List<O>>, SPEC, ?> endpoint;
        private final long experimentId;

        private int numCEs;

        protected AbstractTransEQO(LearnerEndpoint<?, ? extends CounterexampleOutput<List<O>>, SPEC, ?> endpoint,
                                   long experiment) {
            this.endpoint = endpoint;
            this.experimentId = experiment;
        }

        @Override
        public @Nullable DefaultQuery<String, Word<O>> findCounterExample(M hypothesis,
                                                                          Collection<? extends String> collection) {
            var response = endpoint.findCounterExample(experimentId, toSpec(hypothesis, collection));
            if (response == null) {
                return null;
            } else {
                Assert.assertNotEquals(response.output(), hypothesis.computeOutput(response.input()));
                numCEs++;
                return new DefaultQuery<>(Word.epsilon(),
                                          Word.fromList(response.input()),
                                          Word.fromList(response.output()));
            }
        }

        @Override
        public int numberOfCounterexamples() {
            return numCEs;
        }

        protected abstract SPEC toSpec(M hypothesis, Collection<? extends String> inputs);
    }
}
