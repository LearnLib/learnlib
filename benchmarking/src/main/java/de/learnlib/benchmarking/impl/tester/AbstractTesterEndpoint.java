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
package de.learnlib.benchmarking.impl.tester;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import de.learnlib.benchmarking.dto.experiment.input.TesterExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import de.learnlib.benchmarking.entity.DBStatistics;
import de.learnlib.benchmarking.entity.DBTesterExperiment;
import de.learnlib.benchmarking.exception.ExperimentNotFoundException;
import de.learnlib.benchmarking.exception.TypeMismatchException;
import de.learnlib.benchmarking.util.runner.RunnerManager;
import de.learnlib.benchmarking.util.service.AbstractModelService;
import de.learnlib.factory.option.Type;
import de.learnlib.query.DefaultQuery;
import io.avaje.jsonb.JsonType;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.concept.SuffixOutput;
import net.automatalib.ts.simple.SimpleTS;
import net.automatalib.word.Word;
import org.checkerframework.checker.nullness.qual.Nullable;

public abstract class AbstractTesterEndpoint<M extends SimpleTS<?, String> & SuffixOutput<String, D>, D, EQOUT, SPEC, IN, EXPOUT extends ExperimentOutput> {

    private final Provider<EntityManager> entityManager;
    private final RunnerManager runnerManager;
    private final AbstractModelService<M, D, ?, ?, SPEC> modelCache;
    private final JsonType<IN> alphabetSerializer;
    private final Type type;

    public AbstractTesterEndpoint(Provider<EntityManager> entityManager,
                                  RunnerManager runnerManager,
                                  AbstractModelService<M, D, ?, ?, SPEC> modelCache,
                                  JsonType<IN> alphabetSerializer,
                                  Type type) {
        this.entityManager = entityManager;
        this.runnerManager = runnerManager;
        this.modelCache = modelCache;
        this.alphabetSerializer = alphabetSerializer;
        this.type = type;
    }

    protected abstract EQOUT toEQOutput(DefaultQuery<String, D> query);

    protected abstract EXPOUT toExperimentOutput(long id, IN alphabet);

    protected EXPOUT createExperiment(TesterExperimentInput data, IN inputs) {
        final String model = data.model();
        final DBTesterExperiment experiment = new DBTesterExperiment(type,
                                                                     model,
                                                                     data.modelFormat(),
                                                                     alphabetSerializer.toJson(inputs),
                                                                     data.learner());

        entityManager.get().persist(experiment);
        runnerManager.startLearningProcessSync(experiment);

        return toExperimentOutput(experiment.getId(), inputs);
    }

    protected @Nullable EQOUT checkForCounterexamples(@Nullable DBTesterExperiment experiment,
                                                      List<List<String>> testQueries) throws IOException {

        if (experiment == null) {
            throw new ExperimentNotFoundException();
        }

        if (experiment.getType() != type) {
            throw new TypeMismatchException();
        }

        final M hyp = modelCache.getHypothesis(experiment);
        final M sul = modelCache.readFromPath(experiment);

        DefaultQuery<String, D> ce = null;
        int symCount = 0;
        int queryCount = 0;

        for (List<String> q : testQueries) {
            symCount += q.size();
            queryCount++;
            final D hypOut = hyp.computeOutput(q);
            final D sulOut = sul.computeOutput(q);

            if (!Objects.equals(hypOut, sulOut)) {
                ce = new DefaultQuery<>(Word.fromList(q), sulOut);
                break;
            }
        }

        final DBStatistics statistics = experiment.getStatistics();
        final int oldTesterQueries = statistics.getNumberOfTesterQueries();
        final int oldTesterSymbols = statistics.getNumberOfTesterSymbols();
        statistics.setNumberOfTesterQueries(oldTesterQueries + queryCount);
        statistics.setNumberOfTesterSymbols(oldTesterSymbols + symCount);

        if (ce == null) {
            return null;
        } else {
            modelCache.refineHypothesis(experiment, ce);
            return toEQOutput(ce);
        }
    }
}
