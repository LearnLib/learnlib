package de.learnlib.benchmarking.impl.learner;

import de.learnlib.benchmarking.dto.AcceptorResponseDTO;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import de.learnlib.benchmarking.util.service.AbstractModelService;
import de.learnlib.factory.option.Type;
import de.learnlib.query.DefaultQuery;
import io.avaje.jsonb.JsonType;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.concept.SuffixOutput;

public abstract class AbstractAcceptorLearnerEndpoint<M extends SuffixOutput<String, Boolean>, IN, EXPOUT extends ExperimentOutput>
        extends AbstractLearnerEndpoint<M, Boolean, IN, Boolean, AcceptorResponseDTO, EXPOUT> {

    public AbstractAcceptorLearnerEndpoint(Provider<EntityManager> entityManager,
                                           AbstractModelService<M, Boolean, ?, ?, ?> modelService,
                                           JsonType<EQOConfig> eqoSerializer,
                                           JsonType<IN> alphabetSerializer,
                                           Type type) {
        super(entityManager, modelService, eqoSerializer, alphabetSerializer, type);
    }

    @Override
    protected Boolean toMQOutput(Boolean out) {
        return out;
    }

    @Override
    protected AcceptorResponseDTO toEQOutput(DefaultQuery<String, Boolean> out) {
        return new AcceptorResponseDTO(out.getInput().asList(), out.getOutput());
    }

}
