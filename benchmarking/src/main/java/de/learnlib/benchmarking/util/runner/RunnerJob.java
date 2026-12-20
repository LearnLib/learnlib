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
package de.learnlib.benchmarking.util.runner;

import java.util.function.BiFunction;
import java.util.function.Function;

import de.learnlib.algorithm.LearningAlgorithm;
import de.learnlib.benchmarking.entity.DBRunnerExperiment;
import de.learnlib.benchmarking.entity.DBRunnerExperiment.Status;
import de.learnlib.benchmarking.entity.DBStatistics;
import de.learnlib.benchmarking.util.statistic.SimCountEQOracle;
import de.learnlib.benchmarking.util.statistic.SimCountOracle;
import de.learnlib.factory.adapter.Constructor;
import de.learnlib.oracle.EquivalenceOracle;
import de.learnlib.oracle.MembershipOracle;
import de.learnlib.util.Experiment;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.automaton.concept.FiniteRepresentation;
import net.automatalib.automaton.concept.SuffixOutput;

public class RunnerJob<M extends SuffixOutput<String, D> & FiniteRepresentation, D, A extends Alphabet<String>>
        implements Runnable {

    private final long experimentId;
    private final EntityManagerFactory emf;
    private final Experiment<M, String, D> exp;
    private final A alphabet;
    private final BiFunction<M, A, String> hypothesisSerializer;
    private final SimCountOracle<M, String, D> learnerCounter;
    private final SimCountOracle<M, String, D> testerCounter;
    private final SimCountEQOracle<M, String, D> eqCounter;

    public RunnerJob(DBRunnerExperiment experiment,
                     M model,
                     A alphabet,
                     EntityManagerFactory emf,
                     Function<MembershipOracle<String, D>, EquivalenceOracle<M, String, D>> eqoCreator,
                     Constructor<A, M, String, D, MembershipOracle<String, D>> learnerCreator,
                     BiFunction<M, A, String> hypothesisSerializer) {

        final SimCountOracle<M, String, D> learnerCounter = new SimCountOracle<>(model);
        final SimCountOracle<M, String, D> testerCounter = new SimCountOracle<>(model);
        final EquivalenceOracle<M, String, D> eqo = eqoCreator.apply(testerCounter);
        final SimCountEQOracle<M, String, D> eqCounter = new SimCountEQOracle<>(eqo);

        final LearningAlgorithm<M, String, D> learner = learnerCreator.constructLearner(alphabet, learnerCounter);
        final Experiment<M, String, D> exp = new Experiment<>(learner, eqCounter, alphabet);

        this.experimentId = experiment.getId();
        this.emf = emf;
        this.exp = exp;
        this.alphabet = alphabet;
        this.hypothesisSerializer = hypothesisSerializer;
        this.learnerCounter = learnerCounter;
        this.testerCounter = testerCounter;
        this.eqCounter = eqCounter;
    }

    @Override
    public void run() {
        RunnerManager.LOGGER.info("Starting job for experiment {}", experimentId);
        exp.run();

        try (EntityManager em = emf.createEntityManager()) {
            final EntityTransaction tx = em.getTransaction();
            boolean succeeded = false;
            try {
                tx.begin();

                final DBRunnerExperiment experiment = em.find(DBRunnerExperiment.class, experimentId);
                experiment.setStatus(Status.FINISHED);
                experiment.setFinalHypothesisAsJson(hypothesisSerializer.apply(exp.getFinalHypothesis(), alphabet));

                final DBStatistics statistics = experiment.getStatistics();
                statistics.setNumberOfLearnerQueries(learnerCounter.getNumberOfQueries());
                statistics.setNumberOfLearnerSymbols(learnerCounter.getNumberOfSymbols());
                statistics.setNumberOfTesterQueries(testerCounter.getNumberOfQueries());
                statistics.setNumberOfTesterSymbols(testerCounter.getNumberOfSymbols());
                statistics.setNumberOfCounterexamples(eqCounter.getNumberOfCounterexamples());

                tx.commit();
                succeeded = true; // sneaky way of preventing "catch (Exception e)"
            } finally {
                if (!succeeded && tx.isActive()) {
                    tx.rollback();
                }
            }
        }

        RunnerManager.LOGGER.info("Finished job for experiment {}", experimentId);
    }
}
