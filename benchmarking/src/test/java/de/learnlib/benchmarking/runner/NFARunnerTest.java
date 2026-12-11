package de.learnlib.benchmarking.runner;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.Util;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpointNFA;
import de.learnlib.benchmarking.learner.NFALearnerTest;
import de.learnlib.factory.option.EQOracle;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import net.automatalib.serialization.json.model.NFASpecification;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Factory;

public class NFARunnerTest extends AbstractRunnerTest<NFASpecification> {

    @Factory(dataProvider = "configs")
    public NFARunnerTest(Learner learner, EQOracle oracle) {
        super(learner, oracle);
    }

    @DataProvider(name = "configs")
    public static Object[][] configs() {
        return buildConfig(Util::isValidNFALearner, Util::isValidNFAOracle);
    }

    @Override
    protected Type getType() {
        return Type.NFA;
    }

    @Override
    protected String getModel() {
        return NFALearnerTest.MODEL;
    }

    @Override
    protected HypothesisEndpoint<NFASpecification> getHypothesisEndpoint() {
        return ServerLifecycleListener.getClient().create(HypothesisEndpointNFA.class);
    }

}
