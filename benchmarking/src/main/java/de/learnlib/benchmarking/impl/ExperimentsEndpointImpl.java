package de.learnlib.benchmarking.impl;

import java.util.List;

import de.learnlib.benchmarking.dto.experiment.ExperimentDTO;
import de.learnlib.benchmarking.entity.DBExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import io.avaje.http.api.Controller;
import io.avaje.http.api.Get;
import io.avaje.http.api.Path;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;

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
        var em = entityManager.get();
        var builder = em.getCriteriaBuilder();
        var q = builder.createQuery(DBExperiment.class);
        var from = q.from(DBExperiment.class);
        var query = em.createQuery(q.select(from));

        return query.getResultStream().map(ExperimentDTO::new).toList();
    }
}



