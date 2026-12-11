package de.learnlib.benchmarking.impl.hypothesis;

import java.io.IOException;

import de.learnlib.benchmarking.api.HypothesisEndpointNFA;
import de.learnlib.benchmarking.entity.DBExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.service.ModelServiceNFA;
import de.learnlib.factory.option.Type;
import io.avaje.http.api.Controller;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.model.NFASpecification;
import net.automatalib.util.automaton.Automata;
import net.automatalib.util.automaton.fsa.NFAs;

@Controller
public class HypothesisEndpointNFAImpl extends AbstractHypothesisEndpointImpl implements HypothesisEndpointNFA {

    private final ModelServiceNFA modelService;

    public HypothesisEndpointNFAImpl(Provider<EntityManager> em, ModelServiceNFA modelService) {
        super(em, Type.NFA);
        this.modelService = modelService;
    }

    @Override
    @Transactional
    public NFASpecification getHypothesis(long id) throws IOException {
        return modelService.hypToSpec(getExperiment(id));
    }

    @Override
    @Transactional
    public boolean testEquivalence(long id, NFASpecification hypothesis) throws IOException, FormatException {
        final DBExperiment experiment = getExperiment(id);
        final NFA<?, String> sul = modelService.readFromPath(experiment);
        final NFA<?, String> dfa = hypothesis.toNFA().model;
        final Alphabet<String> symbols = Alphabets.fromCollection(hypothesis.inputs().symbols());
        return Automata.testEquivalence(NFAs.determinize(sul, symbols), NFAs.determinize(dfa, symbols), symbols);
    }
}
