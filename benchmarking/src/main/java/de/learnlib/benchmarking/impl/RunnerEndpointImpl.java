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
package de.learnlib.benchmarking.impl;

import java.io.IOException;

import de.learnlib.benchmarking.api.RunnerEndpoint;
import de.learnlib.benchmarking.dto.experiment.input.RunnerExperimentInput;
import de.learnlib.benchmarking.entity.DBRunnerExperiment;
import de.learnlib.benchmarking.entity.DBRunnerExperiment.Status;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.runner.RunnerManager;
import de.learnlib.factory.option.Format;
import de.learnlib.factory.option.Type;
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
        final Type type = data.type();
        final String model = data.model();
        final Format format = data.modelFormat();
        final DBRunnerExperiment experiment = new DBRunnerExperiment(type,
                                                                     model,
                                                                     format,
                                                                     runnerManager.inputsAsJson(type, model, format),
                                                                     Status.RUNNING);
        @SuppressWarnings("PMD.CloseResource") // this call doesn't open a new resource
        final EntityManager em = entityManager.get();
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



