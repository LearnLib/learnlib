package de.learnlib.benchmarking.runner;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.Util;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpointDFA;
import de.learnlib.benchmarking.learner.DFALearnerTest;
import de.learnlib.factory.option.EQOracle;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import net.automatalib.serialization.json.model.DFASpecification;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Factory;

public class DFARunnerTest extends AbstractRunnerTest<DFASpecification> {

    @Factory(dataProvider = "configs")
    public DFARunnerTest(Learner learner, EQOracle oracle) {
        super(learner, oracle);
    }

    @DataProvider(name = "configs")
    public static Object[][] configs() {
        return buildConfig(Util::isValidDFALearner, Util::isValidDFAOracle);
    }

    @Override
    protected Type getType() {
        return Type.DFA;
    }

    @Override
    protected String getModel() {
        return DFALearnerTest.MODEL;
    }

    @Override
    protected HypothesisEndpoint<DFASpecification> getHypothesisEndpoint() {
        return ServerLifecycleListener.getClient().create(HypothesisEndpointDFA.class);
    }

}
