/* Copyright (C) 2013-2026 TU Dortmund University
 * This file is part of LearnLib <https://learnlib.de>.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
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

public class MealyRunnerTest extends AbstractRunnerTest<MealySpecification> {

    public MealyRunnerTest() {
        super(MealyLearnerTest.MODEL, MealyLearnerTest.FORMAT);
    }

    @Override
    protected Type getType() {
        return Type.MEALY;
    }

    @Override
    protected HypothesisEndpoint<MealySpecification> getHypothesisEndpoint() {
        return ServerLifecycleListener.provide(HypothesisEndpointMealy.class);
    }

    @Override
    protected boolean isValidLeaner(Learner learner) {
        return Util.isValidMealyLearner(learner);
    }

    @Override
    protected boolean isValidOracle(EQOracle oracle) {
        return Util.isValidMealyOracle(oracle);
    }

}
