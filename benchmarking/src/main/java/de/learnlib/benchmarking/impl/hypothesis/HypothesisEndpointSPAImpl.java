package de.learnlib.benchmarking.impl.hypothesis;

import java.io.IOException;

import de.learnlib.benchmarking.api.HypothesisEndpointSPA;
import de.learnlib.benchmarking.entity.DBExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.service.ModelServiceSPA;
import de.learnlib.factory.option.Type;
import io.avaje.http.api.Controller;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.procedural.SPA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.model.SPASpecification;
import net.automatalib.util.automaton.procedural.SPAs;

@Controller
public class HypothesisEndpointSPAImpl extends AbstractHypothesisEndpointImpl implements HypothesisEndpointSPA {

    private final ModelServiceSPA modelService;

    public HypothesisEndpointSPAImpl(Provider<EntityManager> em, ModelServiceSPA modelService) {
        super(em, Type.SPA);
        this.modelService = modelService;
    }

    @Override
    @Transactional
    public SPASpecification getHypothesis(long id) throws IOException {
        return modelService.hypToSpec(getExperiment(id));
    }

    @Override
    @Transactional
    public boolean testEquivalence(long id, SPASpecification hypothesis) throws IOException, FormatException {
        final DBExperiment experiment = getExperiment(id);
        final SPA<?, String> sul = modelService.readFromPath(experiment);
        final SPA<?, String> spa = hypothesis.toSPA().model;
        return SPAs.testEquivalence(sul, spa, hypothesis.inputs().toAlphabet());
    }
}
