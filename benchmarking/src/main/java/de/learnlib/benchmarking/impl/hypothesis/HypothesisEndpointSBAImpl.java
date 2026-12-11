package de.learnlib.benchmarking.impl.hypothesis;

import java.io.IOException;

import de.learnlib.benchmarking.api.HypothesisEndpointSBA;
import de.learnlib.benchmarking.entity.DBExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.service.ModelServiceSBA;
import de.learnlib.factory.option.Type;
import io.avaje.http.api.Controller;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.procedural.SBA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.model.SBASpecification;
import net.automatalib.util.automaton.procedural.SBAs;

@Controller
public class HypothesisEndpointSBAImpl extends AbstractHypothesisEndpointImpl implements HypothesisEndpointSBA {

    private final ModelServiceSBA modelService;

    public HypothesisEndpointSBAImpl(Provider<EntityManager> em, ModelServiceSBA modelService) {
        super(em, Type.SBA);
        this.modelService = modelService;
    }

    @Override
    @Transactional
    public SBASpecification getHypothesis(long id) throws IOException {
        return modelService.hypToSpec(getExperiment(id));
    }

    @Override
    @Transactional
    public boolean testEquivalence(long id, SBASpecification hypothesis) throws IOException, FormatException {
        final DBExperiment experiment = getExperiment(id);
        final SBA<?, String> sul = modelService.readFromPath(experiment);
        final SBA<?, String> sba = hypothesis.toSBA().model;
        return SBAs.testEquivalence(sul, sba, hypothesis.inputs().toAlphabet());
    }
}
