package de.learnlib.benchmarking.impl;

import de.learnlib.benchmarking.api.StatisticsEndpoint;
import de.learnlib.benchmarking.dto.StatisticsDTO;
import de.learnlib.benchmarking.entity.DBExperiment;
import de.learnlib.benchmarking.entity.DBRunnerExperiment;
import de.learnlib.benchmarking.entity.DBRunnerExperiment.Status;
import de.learnlib.benchmarking.exception.ExperimentNotYetFinishedException;
import de.learnlib.benchmarking.util.filter.Transactional;
import io.avaje.http.api.Controller;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;

@Controller
public class StatisticsEndpointImpl implements StatisticsEndpoint {

    private final Provider<EntityManager> entityManager;

    public StatisticsEndpointImpl(Provider<EntityManager> em) {
        this.entityManager = em;
    }

    @Override
    @Transactional
    public StatisticsDTO getStatistics(long id) {
        var q = entityManager.get().find(DBExperiment.class, id);

        if (q instanceof DBRunnerExperiment exp && exp.getStatus() == Status.RUNNING) {
            throw new ExperimentNotYetFinishedException();
        }

        return new StatisticsDTO(q.getStatistics());
    }
}
