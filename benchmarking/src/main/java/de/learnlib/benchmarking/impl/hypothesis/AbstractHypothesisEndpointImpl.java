package de.learnlib.benchmarking.impl.hypothesis;

import de.learnlib.benchmarking.entity.DBExperiment;
import de.learnlib.benchmarking.exception.ExperimentNotFoundException;
import de.learnlib.benchmarking.exception.TypeMismatchException;
import de.learnlib.factory.option.Type;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;

public abstract class AbstractHypothesisEndpointImpl {

    private final Provider<EntityManager> entityManager;
    private final Type type;

    public AbstractHypothesisEndpointImpl(Provider<EntityManager> em, Type type) {
        this.entityManager = em;
        this.type = type;
    }

    protected DBExperiment getExperiment(long id) {
        var experiment = this.entityManager.get().find(DBExperiment.class, id);

        if (experiment == null) {
            throw new ExperimentNotFoundException();
        }

        if (experiment.getType() != type) {
            throw new TypeMismatchException();
        }

        return experiment;
    }
}
