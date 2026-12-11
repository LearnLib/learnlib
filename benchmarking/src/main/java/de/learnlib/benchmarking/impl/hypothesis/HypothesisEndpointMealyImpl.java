package de.learnlib.benchmarking.impl.hypothesis;

import java.io.IOException;

import de.learnlib.benchmarking.api.HypothesisEndpointMealy;
import de.learnlib.benchmarking.entity.DBExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.service.ModelServiceMealy;
import de.learnlib.factory.option.Type;
import io.avaje.http.api.Controller;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.model.MealySpecification;
import net.automatalib.util.automaton.Automata;

@Controller
public class HypothesisEndpointMealyImpl extends AbstractHypothesisEndpointImpl implements HypothesisEndpointMealy {

    private final ModelServiceMealy modelService;

    public HypothesisEndpointMealyImpl(Provider<EntityManager> em, ModelServiceMealy modelService) {
        super(em, Type.MEALY);
        this.modelService = modelService;
    }

    @Override
    @Transactional
    public MealySpecification getHypothesis(long id) throws IOException {
        return modelService.hypToSpec(getExperiment(id));
    }

    @Override
    @Transactional
    public boolean testEquivalence(long id, MealySpecification hypothesis) throws IOException, FormatException {
        final DBExperiment experiment = getExperiment(id);
        final MealyMachine<?, String, ?, String> sul = modelService.readFromPath(experiment);
        final MealyMachine<?, String, ?, String> mealy = hypothesis.toMealy().model;
        return Automata.testEquivalence(sul, mealy, hypothesis.inputs().symbols());
    }
}
