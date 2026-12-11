package de.learnlib.benchmarking.impl.hypothesis;

import java.io.IOException;

import de.learnlib.benchmarking.api.HypothesisEndpointDFA;
import de.learnlib.benchmarking.entity.DBExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.service.ModelServiceDFA;
import de.learnlib.factory.option.Type;
import io.avaje.http.api.Controller;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.fsa.DFA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.model.DFASpecification;
import net.automatalib.util.automaton.Automata;

@Controller
public class HypothesisEndpointDFAImpl extends AbstractHypothesisEndpointImpl implements HypothesisEndpointDFA {

    private final ModelServiceDFA modelService;

    public HypothesisEndpointDFAImpl(Provider<EntityManager> em, ModelServiceDFA modelService) {
        super(em, Type.DFA);
        this.modelService = modelService;
    }

    @Override
    @Transactional
    public DFASpecification getHypothesis(long id) throws IOException {
        return modelService.hypToSpec(getExperiment(id));
    }

    @Override
    @Transactional
    public boolean testEquivalence(long id, DFASpecification hypothesis) throws IOException, FormatException {
        final DBExperiment experiment = getExperiment(id);
        final DFA<?, String> sul = modelService.readFromPath(experiment);
        final DFA<?, String> dfa = hypothesis.toDFA().model;
        return Automata.testEquivalence(sul, dfa, hypothesis.inputs().symbols());
    }
}
