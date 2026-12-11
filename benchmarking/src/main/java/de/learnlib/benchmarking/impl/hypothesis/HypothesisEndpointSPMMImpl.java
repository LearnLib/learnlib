package de.learnlib.benchmarking.impl.hypothesis;

import java.io.IOException;

import de.learnlib.benchmarking.api.HypothesisEndpointSPMM;
import de.learnlib.benchmarking.entity.DBExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.service.ModelServiceSPMM;
import de.learnlib.factory.option.Type;
import io.avaje.http.api.Controller;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.procedural.SPMM;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.model.SPMMSpecification;
import net.automatalib.util.automaton.procedural.SPMMs;

@Controller
public class HypothesisEndpointSPMMImpl extends AbstractHypothesisEndpointImpl implements HypothesisEndpointSPMM {

    private final ModelServiceSPMM modelService;

    public HypothesisEndpointSPMMImpl(Provider<EntityManager> em, ModelServiceSPMM modelService) {
        super(em, Type.SPMM);
        this.modelService = modelService;
    }

    @Override
    @Transactional
    public SPMMSpecification getHypothesis(long id) throws IOException {
        return modelService.hypToSpec(getExperiment(id));
    }

    @Override
    @Transactional
    public boolean testEquivalence(long id, SPMMSpecification hypothesis) throws IOException, FormatException {
        final DBExperiment experiment = getExperiment(id);
        final SPMM<?, String, ?, String> sul = modelService.readFromPath(experiment);
        final SPMM<?, String, ?, String> spmm = hypothesis.toSPMM().model;
        return SPMMs.testEquivalence(sul, spmm, hypothesis.inputs().toAlphabet());
    }
}
