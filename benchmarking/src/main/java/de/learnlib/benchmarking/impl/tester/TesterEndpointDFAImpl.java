package de.learnlib.benchmarking.impl.tester;

import java.io.IOException;
import java.util.List;

import de.learnlib.benchmarking.api.TesterEndpointDFA;
import de.learnlib.benchmarking.dto.AcceptorResponseDTO;
import de.learnlib.benchmarking.dto.experiment.input.TesterExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.RegularExperimentOutput;
import de.learnlib.benchmarking.entity.DBTesterExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.runner.RunnerManager;
import de.learnlib.benchmarking.util.service.ModelServiceDFA;
import de.learnlib.factory.option.Type;
import de.learnlib.query.DefaultQuery;
import io.avaje.http.api.Controller;
import io.avaje.jsonb.JsonType;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.fsa.DFA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.model.DFASpecification;
import net.automatalib.serialization.json.model.input.RegularInputs;
import org.checkerframework.checker.nullness.qual.Nullable;

@Controller
public class TesterEndpointDFAImpl
        extends AbstractTesterEndpoint<DFA<?, String>, Boolean, AcceptorResponseDTO, DFASpecification, RegularInputs, RegularExperimentOutput>
        implements TesterEndpointDFA {

    private final Provider<EntityManager> entityManager;
    private final ModelServiceDFA modelServiceDFA;

    public TesterEndpointDFAImpl(Provider<EntityManager> em,
                                 ModelServiceDFA modelServiceDFA,
                                 RunnerManager runnerManager,
                                 JsonType<RegularInputs> alphabetSerializer) {
        super(em, runnerManager, modelServiceDFA, alphabetSerializer, Type.DFA);
        this.entityManager = em;
        this.modelServiceDFA = modelServiceDFA;
    }

    @Override
    protected AcceptorResponseDTO toEQOutput(DefaultQuery<String, Boolean> query) {
        return new AcceptorResponseDTO(query);
    }

    @Override
    protected RegularExperimentOutput toExperimentOutput(long id, RegularInputs alphabet) {
        return new RegularExperimentOutput(id, alphabet);
    }

    @Override
    @Transactional
    public RegularExperimentOutput createExperiment(TesterExperimentInput data) throws IOException, FormatException {
        RegularInputs inputs = modelServiceDFA.getInputs(data.model());
        return super.createExperiment(data, inputs);
    }

    @Override
    @Transactional
    public @Nullable AcceptorResponseDTO checkForCounterexamples(long id, List<List<String>> testQueries)
            throws IOException {
        return super.checkForCounterexamples(entityManager.get().find(DBTesterExperiment.class, id), testQueries);
    }
}
