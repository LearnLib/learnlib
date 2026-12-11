package de.learnlib.benchmarking.impl.learner;

import java.util.List;

import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.TransducerResponseDTO;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import de.learnlib.benchmarking.util.service.AbstractModelService;
import de.learnlib.factory.option.Type;
import de.learnlib.query.DefaultQuery;
import io.avaje.jsonb.JsonType;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.concept.SuffixOutput;
import net.automatalib.word.Word;

public abstract class AbstractTransducerLearnerEndpoint<M extends SuffixOutput<String, Word<String>>, IN, EXPOUT extends ExperimentOutput>
        extends AbstractLearnerEndpoint<M, Word<String>, IN, List<String>, TransducerResponseDTO, EXPOUT> {

    public AbstractTransducerLearnerEndpoint(Provider<EntityManager> entityManager,
                                             AbstractModelService<M, Word<String>, ?, ?, ?> modelService,
                                             JsonType<EQOConfig> eqoSerializer,
                                             JsonType<IN> alphabetSerializer,
                                             Type type) {
        super(entityManager, modelService, eqoSerializer, alphabetSerializer, type);
    }

    @Override
    protected List<String> toMQOutput(Word<String> out) {
        return out.asList();
    }

    @Override
    protected TransducerResponseDTO toEQOutput(DefaultQuery<String, Word<String>> out) {
        return new TransducerResponseDTO(out.getInput().asList(), out.getOutput().asList());
    }

}
