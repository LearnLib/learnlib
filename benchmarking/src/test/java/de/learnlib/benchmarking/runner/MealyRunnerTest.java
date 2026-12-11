package de.learnlib.benchmarking.runner;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.Util;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpointMealy;
import de.learnlib.benchmarking.learner.MealyLearnerTest;
import de.learnlib.factory.option.EQOracle;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import net.automatalib.serialization.json.model.MealySpecification;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Factory;

public class MealyRunnerTest extends AbstractRunnerTest<MealySpecification> {

    @Factory(dataProvider = "configs")
    public MealyRunnerTest(Learner learner, EQOracle oracle) {
        super(learner, oracle);
    }

    @DataProvider(name = "configs")
    public static Object[][] configs() {
        return buildConfig(Util::isValidMealyLearner, Util::isValidMealyOracle);
    }

    @Override
    protected Type getType() {
        return Type.MEALY;
    }

    @Override
    protected String getModel() {
        return MealyLearnerTest.MODEL;
    }

    @Override
    protected HypothesisEndpoint<MealySpecification> getHypothesisEndpoint() {
        return ServerLifecycleListener.getClient().create(HypothesisEndpointMealy.class);
    }

}
