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
package de.learnlib.benchmarking;

import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import de.learnlib.benchmarking.api.ExperimentsEndpoint;
import de.learnlib.benchmarking.api.LearnerEndpointDFA;
import de.learnlib.benchmarking.api.RunnerEndpoint;
import de.learnlib.benchmarking.api.TesterEndpointMealy;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.experiment.ExperimentDTO;
import de.learnlib.benchmarking.dto.experiment.input.LearnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.input.RunnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.input.TesterExperimentInput;
import de.learnlib.benchmarking.entity.AbstractDBExperiment.Kind;
import de.learnlib.benchmarking.learner.DFALearnerTest;
import de.learnlib.benchmarking.learner.MealyLearnerTest;
import de.learnlib.benchmarking.learner.SPALearnerTest;
import de.learnlib.factory.option.EQOParams;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import net.automatalib.exception.FormatException;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ExperimentsTest {

    private static final EQOConfig DUMMY_CONFIG = new EQOConfig(Collections.emptyList(), new EQOParams());

    @Test
    public void testLeanerExperiment() throws IOException, FormatException {
        final var learnerEndpoint = ServerLifecycleListener.getClient().create(LearnerEndpointDFA.class);
        final var learnerExperiment = learnerEndpoint.createExperiment(new LearnerExperimentInput(DFALearnerTest.MODEL,
                                                                                                  DFALearnerTest.FORMAT,
                                                                                                  DUMMY_CONFIG));

        testExperiments(learnerExperiment.id(), Kind.LEARNER, DFALearnerTest.MODEL, Type.DFA);
    }

    @Test
    public void testTesterExperiment() throws IOException, FormatException {
        final var testerEndpoint = ServerLifecycleListener.getClient().create(TesterEndpointMealy.class);
        final var testerExperiment = testerEndpoint.createExperiment(new TesterExperimentInput(MealyLearnerTest.MODEL,
                                                                                               MealyLearnerTest.FORMAT,
                                                                                               Learner.TTT));
        testExperiments(testerExperiment.id(), Kind.TESTER, MealyLearnerTest.MODEL, Type.MEALY);
    }

    @Test
    public void testRunnerExperiment() throws IOException, FormatException {
        final var runnerEndpoint = ServerLifecycleListener.getClient().create(RunnerEndpoint.class);
        final var runnerExperiment = runnerEndpoint.createExperiment(new RunnerExperimentInput(Type.SPA,
                                                                                               SPALearnerTest.MODEL,
                                                                                               SPALearnerTest.FORMAT,
                                                                                               Learner.TTT,
                                                                                               DUMMY_CONFIG));
        testExperiments(runnerExperiment, Kind.RUNNER, SPALearnerTest.MODEL, Type.SPA);
    }

    @Test(dependsOnMethods = {"testLeanerExperiment", "testTesterExperiment", "testRunnerExperiment"})
    public void testFetchingAllExperiments() {
        var experimentsEndpoint = ServerLifecycleListener.getClient().create(ExperimentsEndpoint.class);
        var experiments = experimentsEndpoint.getAllExperiments();

        Assert.assertNotNull(experiments);
        // there may be more than 3 experiments if other tests ran before us
        Assert.assertTrue(experiments.size() >= 3);
    }

    private void testExperiments(long experimentId, Kind kind, String model, Type type) {
        var experimentsEndpoint = ServerLifecycleListener.getClient().create(ExperimentsEndpoint.class);
        var experiments = experimentsEndpoint.getAllExperiments();

        Assert.assertNotNull(experiments);
        Assert.assertFalse(experiments.isEmpty());

        var experimentsMap = experiments.stream().collect(Collectors.groupingBy(ExperimentDTO::id));
        for (List<ExperimentDTO> value : experimentsMap.values()) {
            Assert.assertEquals(value.size(), 1);
        }

        var learnerValue = experimentsMap.get(experimentId).getFirst();
        Assert.assertEquals(learnerValue.kind(), kind);
        Assert.assertEquals(learnerValue.model(), model);
        Assert.assertEquals(learnerValue.type(), type);
        Assert.assertTrue(learnerValue.timestamp().isBefore(ZonedDateTime.now()));

    }
}
