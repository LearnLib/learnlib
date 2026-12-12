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
package de.learnlib.benchmarking.impl.learner;

import java.util.ArrayList;
import java.util.List;

import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.experiment.input.LearnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import de.learnlib.benchmarking.entity.DBLearnerExperiment;
import de.learnlib.benchmarking.entity.DBStatistics;
import de.learnlib.benchmarking.exception.ExperimentNotFoundException;
import de.learnlib.benchmarking.exception.TypeMismatchException;
import de.learnlib.benchmarking.util.SimCountOracle;
import de.learnlib.benchmarking.util.service.AbstractModelService;
import de.learnlib.factory.option.Type;
import de.learnlib.oracle.EquivalenceOracle;
import de.learnlib.query.DefaultQuery;
import io.avaje.jsonb.JsonType;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.automaton.concept.SuffixOutput;
import net.automatalib.serialization.InputModelData;
import net.automatalib.ts.simple.SimpleTS;
import org.checkerframework.checker.nullness.qual.Nullable;

public abstract class AbstractLearnerEndpoint<M extends SimpleTS<?, String> & SuffixOutput<String, D>, D, IN, MQOUT, EQOUT, EXPOUT extends ExperimentOutput> {

    private final Provider<EntityManager> entityManager;
    protected final AbstractModelService<M, D, ?, ?, ?> modelService;
    private final JsonType<EQOConfig> eqoSerializer;
    private final JsonType<IN> alphabetSerializer;
    private final Type type;

    public AbstractLearnerEndpoint(Provider<EntityManager> entityManager,
                                   AbstractModelService<M, D, ?, ?, ?> modelService,
                                   JsonType<EQOConfig> eqoSerializer,
                                   JsonType<IN> alphabetSerializer,
                                   Type type) {
        this.entityManager = entityManager;
        this.modelService = modelService;
        this.eqoSerializer = eqoSerializer;
        this.alphabetSerializer = alphabetSerializer;
        this.type = type;
    }

    protected abstract MQOUT toMQOutput(D out);

    protected abstract EQOUT toEQOutput(DefaultQuery<String, D> out);

    protected abstract EXPOUT toExperimentOutput(long id, IN alphabet);

    protected EXPOUT createExperiment(LearnerExperimentInput data, IN alphabet) {
        final DBLearnerExperiment experiment = new DBLearnerExperiment(type,
                                                                       data.model(),
                                                                       data.modelFormat(),
                                                                       alphabetSerializer.toJson(alphabet),
                                                                       eqoSerializer.toJson(data.eqoConfig()));

        entityManager.get().persist(experiment);

        return toExperimentOutput(experiment.getId(), alphabet);
    }

    protected List<MQOUT> answerQueries(@Nullable DBLearnerExperiment experiment, List<List<String>> queries) {

        if (experiment == null) {
            throw new ExperimentNotFoundException();
        }

        if (experiment.getType() != type) {
            throw new TypeMismatchException();
        }

        final M model = modelService.readFromPath(experiment);
        final DBStatistics statistics = experiment.getStatistics();

        final int oldQueries = statistics.getNumberOfLearnerQueries();
        final int oldSymbols = statistics.getNumberOfLearnerSymbols();

        final int newQueries = queries.size();
        final List<MQOUT> result = new ArrayList<>(newQueries);
        int newSymbols = 0;

        for (List<String> query : queries) {
            newSymbols += query.size();
            result.add(toMQOutput(model.computeOutput(query)));
        }

        statistics.setNumberOfLearnerQueries(oldQueries + newQueries);
        statistics.setNumberOfLearnerSymbols(oldSymbols + newSymbols);

        return result;
    }

    protected @Nullable EQOUT findCounterExample(@Nullable DBLearnerExperiment experiment,
                                                 InputModelData<String, M> model) {

        if (experiment == null) {
            throw new ExperimentNotFoundException();
        }

        if (experiment.getType() != type) {
            throw new TypeMismatchException();
        }

        final M hyp = model.model;
        final Alphabet<String> alphabet = model.alphabet;

        final M sul = modelService.readFromPath(experiment);
        final SimCountOracle<M, String, D> mqo = new SimCountOracle<>(sul);
        final EquivalenceOracle<M, String, D> eqo =
                modelService.getEQO(eqoSerializer.fromJson(experiment.getEqoConfigAsJson()), mqo);

        final DefaultQuery<String, D> ce = eqo.findCounterExample(hyp, alphabet);

        final DBStatistics statistics = experiment.getStatistics();
        final int oldQueries = statistics.getNumberOfTesterQueries();
        final int oldSymbols = statistics.getNumberOfTesterSymbols();
        final int newQueries = mqo.getNumberOfQueries();
        final int newSymbols = mqo.getNumberOfSymbols();

        statistics.setNumberOfTesterQueries(oldQueries + newQueries);
        statistics.setNumberOfTesterSymbols(oldSymbols + newSymbols);

        if (ce == null) {
            return null;
        } else {
            return toEQOutput(ce);
        }
    }
}
