package de.learnlib.benchmarking.runner;

import java.util.Arrays;
import java.util.Collections;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.Util;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpointSPA;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.learner.SPALearnerTest;
import de.learnlib.factory.option.EQOParams.Samples;
import de.learnlib.factory.option.EQOracle;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import net.automatalib.serialization.json.model.SPASpecification;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Factory;

public class SPARunnerTest extends AbstractRunnerTest<SPASpecification> {

    @Factory(dataProvider = "configs")
    public SPARunnerTest(Learner learner, EQOracle oracle) {
        super(learner, oracle);
    }

    @DataProvider(name = "configs")
    public static Object[][] configs() {
        return buildConfig(Util::isValidSPALearner, Util::isValidSPAOracle);
    }

    @Override
    protected Type getType() {
        return Type.SPA;
    }

    @Override
    protected String getModel() {
        return SPALearnerTest.MODEL;
    }

    @Override
    protected HypothesisEndpoint<SPASpecification> getHypothesisEndpoint() {
        return ServerLifecycleListener.getClient().create(HypothesisEndpointSPA.class);
    }

    @Override
    protected EQOConfig buildConfig(EQOracle oracle) {
        var config = super.buildConfig(oracle);
        var params = config.params();
        params.samples = new Samples();
        params.samples.samples = Collections.singletonList("F a F G c R R a R");
        params.samples.split = " ";

        return new EQOConfig(Arrays.asList(EQOracle.SAMPLE, config.oracles().get(0)), params);
    }
}
