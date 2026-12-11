package de.learnlib.benchmarking.impl.hypothesis;

import java.io.IOException;

import de.learnlib.benchmarking.api.HypothesisEndpointVPA;
import de.learnlib.benchmarking.entity.DBExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.service.ModelServiceVPA;
import de.learnlib.factory.option.Type;
import io.avaje.http.api.Controller;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.model.OneSEVPASpecification;
import net.automatalib.util.automaton.vpa.OneSEVPAs;

@Controller
public class HypothesisEndpointVPAImpl extends AbstractHypothesisEndpointImpl implements HypothesisEndpointVPA {

    private final ModelServiceVPA modelService;

    public HypothesisEndpointVPAImpl(Provider<EntityManager> em, ModelServiceVPA modelService) {
        super(em, Type.VPA);
        this.modelService = modelService;
    }

    @Override
    @Transactional
    public OneSEVPASpecification getHypothesis(long id) throws IOException {
        return modelService.hypToSpec(getExperiment(id));
    }

    @Override
    @Transactional
    public boolean testEquivalence(long id, OneSEVPASpecification hypothesis) throws IOException, FormatException {
        final DBExperiment experiment = getExperiment(id);
        final OneSEVPA<?, String> sul = modelService.readFromPath(experiment);
        final OneSEVPA<?, String> vpa = hypothesis.toOneSEVPA().model;
        return OneSEVPAs.testEquivalence(sul, vpa, hypothesis.inputs().toAlphabet());
    }
}
