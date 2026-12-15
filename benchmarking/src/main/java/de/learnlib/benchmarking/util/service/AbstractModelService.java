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
package de.learnlib.benchmarking.util.service;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import de.learnlib.Resumable;
import de.learnlib.algorithm.LearningAlgorithm;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.entity.AbstractDBExperiment;
import de.learnlib.benchmarking.entity.DBRunnerExperiment;
import de.learnlib.benchmarking.entity.DBRunnerExperiment.Status;
import de.learnlib.benchmarking.entity.DBStatistics;
import de.learnlib.benchmarking.entity.DBTesterExperiment;
import de.learnlib.benchmarking.exception.ExperimentNotFoundException;
import de.learnlib.benchmarking.exception.ExperimentNotYetFinishedException;
import de.learnlib.benchmarking.exception.ModelNotLoadableException;
import de.learnlib.benchmarking.util.ForyService;
import de.learnlib.benchmarking.util.LRUCache;
import de.learnlib.benchmarking.util.SimCountOracle;
import de.learnlib.factory.adapter.Constructor;
import de.learnlib.factory.option.Format;
import de.learnlib.factory.option.Learner;
import de.learnlib.oracle.EquivalenceOracle;
import de.learnlib.oracle.MembershipOracle;
import de.learnlib.query.DefaultQuery;
import jakarta.persistence.EntityManagerFactory;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.automaton.concept.SuffixOutput;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.serialization.InputModelSerializer;
import net.automatalib.ts.simple.SimpleTS;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class AbstractModelService<M extends SimpleTS<?, String> & SuffixOutput<String, D>, D, A extends Alphabet<String>, IN, SPEC> {

    private static final Logger LOGGER = LoggerFactory.getLogger(AbstractModelService.class);
    private static final int POOL_SIZE = 64;
    protected static final Path ROOT = Path.of(System.getProperty("de.learnlib.systems.root", "systems/"));

    static {
        try (Stream<Path> stream = Files.walk(ROOT)) {
            stream.filter(Files::isRegularFile).map(ROOT::relativize).forEach(n -> LOGGER.info("Found model '{}'", n));
        } catch (IOException e) {
            LOGGER.error("Error while walking the directory", e);
        }
    }

    private final Map<String, InputModelData<String, M>> cache;

    public AbstractModelService() {
        this.cache = new ConcurrentHashMap<>(new LRUCache<>(POOL_SIZE));
    }

    public M readFromPath(AbstractDBExperiment experiment) {

        final String model = experiment.getModel();
        InputModelData<String, M> entry = cache.get(model);

        if (entry == null) {
            final InputModelDeserializer<String, M> deserializer = getDeserializer(experiment.getModelFormat());
            try {
                entry = deserializer.readModel(ROOT.resolve(model).toFile());
                cache.put(model, entry);
            } catch (IOException | FormatException e) {
                throw new ModelNotLoadableException(model, e);
            }
        }

        return entry.model;
    }

    public SPEC hypToSpec(AbstractDBExperiment experiment) throws IOException {
        if (experiment instanceof DBTesterExperiment testerExperiment) {
            return hypToSpec(getHypothesis(testerExperiment), getAlphabet(experiment));
        } else if (experiment instanceof DBRunnerExperiment runnerExperiment) {
            if (runnerExperiment.getStatus() != Status.FINISHED) {
                throw new ExperimentNotYetFinishedException();
            }
            return jsonToSpec(runnerExperiment.getFinalHypothesisAsJson());
        } else {
            throw new ExperimentNotFoundException();
        }
    }

    public abstract SPEC hypToSpec(M hyp, A alphabet);

    public abstract String hypToJson(M hyp, A alphabet);

    public abstract SPEC jsonToSpec(String json);

    public abstract EquivalenceOracle<M, String, D> getEQO(EQOConfig eqoConfig, MembershipOracle<String, D> mqo);

    public abstract Runnable createExperimentRunner(EntityManagerFactory emf,
                                                    DBRunnerExperiment experiment,
                                                    EQOConfig eqoConfig,
                                                    Learner learner);

    public abstract Constructor<A, M, String, D, MembershipOracle<String, D>> getLearnerConstructor(Learner learner);

    public void startLearner(DBTesterExperiment experiment) {
        final A alphabet = getAlphabet(experiment);
        final Constructor<A, M, String, D, MembershipOracle<String, D>> constructor =
                getLearnerConstructor(experiment.getLearner());
        final SimCountOracle<M, String, D> mqo = new SimCountOracle<>(readFromPath(experiment));
        final LearningAlgorithm<M, String, D> learner = constructor.constructLearner(alphabet, mqo);

        if (learner instanceof Resumable<?> resumable) {
            learner.startLearning();
            final DBStatistics statistics = experiment.getStatistics();
            statistics.setNumberOfLearnerQueries(mqo.getNumberOfQueries());
            statistics.setNumberOfLearnerSymbols(mqo.getNumberOfSymbols());
            experiment.setLearnerState(ForyService.toBytes(resumable.suspend()));
        } else {
            throw new IllegalArgumentException("Not a resumable learner");
        }
    }

    public M getHypothesis(DBTesterExperiment experiment) throws IOException {
        final A alphabet = getAlphabet(experiment);
        final Constructor<A, M, String, D, MembershipOracle<String, D>> constructor =
                getLearnerConstructor(experiment.getLearner());
        final SimCountOracle<M, String, D> mqo = new SimCountOracle<>(readFromPath(experiment));
        final LearningAlgorithm<M, String, D> learner = constructor.constructLearner(alphabet, mqo);

        if (learner instanceof Resumable<?> resumable) {
            resumable.resume(ForyService.fromBytes(experiment.getLearnerState()));
        } else {
            throw new IllegalArgumentException("Not a resumable learner");
        }

        return learner.getHypothesisModel();
    }

    public void refineHypothesis(DBTesterExperiment experiment, DefaultQuery<String, D> counterexample) {
        final A alphabet = getAlphabet(experiment);
        final Constructor<A, M, String, D, MembershipOracle<String, D>> constructor =
                getLearnerConstructor(experiment.getLearner());
        final SimCountOracle<M, String, D> mqo = new SimCountOracle<>(readFromPath(experiment));
        final LearningAlgorithm<M, String, D> learner = constructor.constructLearner(alphabet, mqo);

        if (learner instanceof Resumable<?> resumable) {
            resumable.resume(ForyService.fromBytes(experiment.getLearnerState()));

            final boolean refined = learner.refineHypothesis(counterexample);
            assert refined;

            final DBStatistics statistics = experiment.getStatistics();
            statistics.increaseNumberOfLearnerQueriesBy(mqo.getNumberOfQueries());
            statistics.increaseNumberOfLearnerSymbolsBy(mqo.getNumberOfSymbols());

            experiment.setLearnerState(ForyService.toBytes(resumable.suspend()));
        } else {
            throw new IllegalArgumentException("Not a resumable learner");
        }
    }

    protected abstract A getAlphabet(AbstractDBExperiment experiment);

    public abstract IN getInputs(String model, Format format) throws IOException, FormatException;

    protected abstract boolean testEquivalence(M sul, M hyp, A alphabet);

    protected abstract InputModelDeserializer<String, M> getDeserializer(Format format);

    protected static class DummySerializer<I, M> implements InputModelSerializer<I, M> {

        @Override
        public void writeModel(OutputStream outputStream, M m, Alphabet<I> alphabet) {}
    }
}
