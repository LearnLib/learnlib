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

import java.util.List;

import de.learnlib.benchmarking.dto.experiment.ExperimentDTO;
import de.learnlib.benchmarking.entity.AbstractDBExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import io.avaje.http.api.Controller;
import io.avaje.http.api.Get;
import io.avaje.http.api.Path;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

@Path("experiments")
@Controller
public class ExperimentsEndpointImpl {

    private final Provider<EntityManager> entityManager;

    public ExperimentsEndpointImpl(Provider<EntityManager> em) {
        this.entityManager = em;
    }

    /**
     * Get a list of all known experiments.
     *
     * @return the list of experiments
     */
    @Get
    @Tag(name = "misc")
    @Transactional
    public List<ExperimentDTO> getAllExperiments() {
        @SuppressWarnings("PMD.CloseResource") // this call doesn't open a new resource
        final EntityManager em = entityManager.get();
        final CriteriaBuilder builder = em.getCriteriaBuilder();
        final CriteriaQuery<AbstractDBExperiment> q = builder.createQuery(AbstractDBExperiment.class);
        final Root<AbstractDBExperiment> from = q.from(AbstractDBExperiment.class);
        final TypedQuery<AbstractDBExperiment> query = em.createQuery(q.select(from));

        return query.getResultStream().map(ExperimentDTO::new).toList();
    }
}



