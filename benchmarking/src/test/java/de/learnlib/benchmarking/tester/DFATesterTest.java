package de.learnlib.benchmarking.tester;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpointDFA;
import de.learnlib.benchmarking.api.LearnerEndpoint;
import de.learnlib.benchmarking.api.LearnerEndpointDFA;
import de.learnlib.benchmarking.api.TesterEndpointDFA;
import de.learnlib.benchmarking.api.TesterEndpointMealy;
import de.learnlib.benchmarking.dto.AcceptorResponseDTO;
import de.learnlib.benchmarking.learner.DFALearnerTest;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.dot.DOTParsers;
import net.automatalib.serialization.json.model.DFASpecification;
import org.testng.Assert;

public class DFATesterTest extends AbstractTesterTest<DFASpecification, AcceptorResponseDTO> {

    @Override
    protected TesterEndpointDFA getTesterEndpointModel() {
        return ServerLifecycleListener.getClient().create(TesterEndpointDFA.class);
    }

    @Override
    protected TesterEndpointMealy getTesterEndpointOther() {
        return ServerLifecycleListener.getClient().create(TesterEndpointMealy.class);
    }

    @Override
    protected LearnerEndpoint<?, AcceptorResponseDTO, ?, ?> getLearnerEndpoint() {
        return ServerLifecycleListener.getClient().create(LearnerEndpointDFA.class);
    }

    @Override
    protected HypothesisEndpoint<DFASpecification> getHypothesisEndpoint() {
        return ServerLifecycleListener.getClient().create(HypothesisEndpointDFA.class);
    }

    @Override
    protected String getModel() {
        return DFALearnerTest.MODEL;
    }

    @Override
    protected Collection<String> getInputs() {
        return DFALearnerTest.DATA.alphabet;
    }

    @Override
    protected DFASpecification getInitialHypothesis() throws IOException, FormatException {
        try (var is = DFATesterTest.class.getResourceAsStream("/init_dfa.dot")) {
            Assert.assertNotNull(is);
            var data = DOTParsers.dfa().readModel(is);
            return DFASpecification.fromDFA(data.model, data.alphabet);
        }
    }

    @Override
    protected DFASpecification getFinalHypothesis() throws IOException, FormatException {
        try (var is = DFATesterTest.class.getResourceAsStream("/final_dfa.dot")) {
            Assert.assertNotNull(is);
            var data = DOTParsers.dfa().readModel(is);
            return DFASpecification.fromDFA(data.model, data.alphabet);
        }
    }

    @Override
    protected List<List<String>> getNonCounterexamples() {
        return Arrays.asList(List.of("0", "1", "1", "1"), List.of("0", "1", "1", "1", "1"));
    }

    @Override
    protected List<String> getCounterexample() {
        return Arrays.asList("0", "1", "0", "1");
    }

    @Override
    protected boolean testCounterexampleInput(AcceptorResponseDTO counterexample) {
        return counterexample.input().equals(getCounterexample());
    }

    @Override
    protected boolean testCounterexampleOutput(AcceptorResponseDTO counterexample) {
        return counterexample.output();
    }
}
