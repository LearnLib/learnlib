package de.learnlib.benchmarking.impl;

import java.io.IOException;
import java.time.ZonedDateTime;

import de.learnlib.benchmarking.api.RunnerEndpoint;
import de.learnlib.benchmarking.dto.experiment.input.RunnerExperimentInput;
import de.learnlib.benchmarking.entity.DBRunnerExperiment;
import de.learnlib.benchmarking.entity.DBRunnerExperiment.Status;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.runner.RunnerManager;
import io.avaje.http.api.Controller;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.exception.FormatException;

/**
 * The endpoint for all experiment related requests.
 */
@Controller
public class RunnerEndpointImpl implements RunnerEndpoint {

    private final Provider<EntityManager> entityManager;
    private final RunnerManager runnerManager;

    public RunnerEndpointImpl(Provider<EntityManager> em, RunnerManager runnerManager) {
        this.entityManager = em;
        this.runnerManager = runnerManager;
    }

    @Override
    @Transactional
    public long createExperiment(RunnerExperimentInput data) throws IOException, FormatException {
        final var model = data.model();
        final var type = data.type();
        final var experiment = new DBRunnerExperiment(type,
                                                      model,
                                                      ZonedDateTime.now(),
                                                      runnerManager.inputsAsJson(type, model),
                                                      Status.RUNNING);
        var em = entityManager.get();
        em.persist(experiment);
        em.flush(); // flush to make data visible in runner

        runnerManager.submitRunnerAsync(experiment,
                                        em.getEntityManagerFactory(),
                                        data.learner(),
                                        type,
                                        data.eqoConfig());

        return experiment.getId();
    }
}



