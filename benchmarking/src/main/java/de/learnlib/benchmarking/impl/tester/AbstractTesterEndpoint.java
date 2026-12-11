package de.learnlib.benchmarking.impl.tester;

import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;

import de.learnlib.benchmarking.dto.experiment.input.TesterExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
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
import net.automatalib.word.Word;
import org.checkerframework.checker.nullness.qual.Nullable;

public abstract class AbstractTesterEndpoint<M extends SuffixOutput<String, D>, D, EQOUT, SPEC, IN, EXPOUT extends ExperimentOutput> {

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
        final var model = data.model();
        final var experiment = new DBTesterExperiment(type,
                                                      model,
                                                      ZonedDateTime.now(),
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

        var hyp = modelCache.getHypothesis(experiment);
        var sul = modelCache.readFromPath(experiment);

        DefaultQuery<String, D> ce = null;
        int symCount = 0;
        int queryCount = 0;

        for (List<String> q : testQueries) {
            symCount += q.size();
            queryCount++;
            var hypOut = hyp.computeOutput(q);
            var sulOut = sul.computeOutput(q);

            if (!Objects.equals(hypOut, sulOut)) {
                ce = new DefaultQuery<>(Word.fromList(q), sulOut);
                break;
            }
        }

        var statistics = experiment.getStatistics();
        var oldTesterQueries = statistics.getNumberOfTesterQueries();
        var oldTesterSymbols = statistics.getNumberOfTesterSymbols();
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
