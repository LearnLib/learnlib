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
package de.learnlib.benchmarking.learner;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.Util;
import de.learnlib.benchmarking.api.LearnerEndpointDFA;
import de.learnlib.benchmarking.api.LearnerEndpointSBA;
import de.learnlib.benchmarking.api.RunnerEndpoint;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.experiment.input.LearnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.input.RunnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.ProceduralExperimentOutput;
import de.learnlib.benchmarking.util.service.ModelServiceSBA;
import de.learnlib.factory.LearnerFactory;
import de.learnlib.factory.option.EQOParams;
import de.learnlib.factory.option.EQOParams.Samples;
import de.learnlib.factory.option.EQOracle;
import de.learnlib.factory.option.Format;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import de.learnlib.oracle.EquivalenceOracle;
import de.learnlib.query.DefaultQuery;
import de.learnlib.util.Experiment;
import net.automatalib.alphabet.ProceduralInputAlphabet;
import net.automatalib.automaton.procedural.SBA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.json.model.SBASpecification;
import net.automatalib.serialization.json.model.input.ProceduralInputs;
import net.automatalib.util.automaton.procedural.SBAs;
import net.automatalib.word.Word;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Factory;

public class SBALearnerTest
        extends AbstractLearnerTest<SBA<?, String>, SBASpecification, ProceduralInputAlphabet<String>, ProceduralExperimentOutput> {

    public static final String MODEL = "sba/palindrome.json";
    public static final Format FORMAT = Format.JSON;
    public static final InputModelData<String, ? extends SBA<?, String>> DATA;

    static {
        try {
            DATA = ModelServiceSBA.readSBA(MODEL, FORMAT);
        } catch (IOException | FormatException e) {
            throw new RuntimeException(e);
        }
    }

    @Factory(dataProviderClass = Util.class, dataProvider = "validSBALearners")
    public SBALearnerTest(Learner learner) {
        super(learner, MODEL, FORMAT, (ProceduralInputAlphabet<String>) DATA.alphabet);
    }

    @BeforeClass
    public void beforeClass() {
        Assert.assertTrue(SBAs.isValid(DATA.model));
    }

    @Override
    protected LearnerEndpointSBA getLearnerEndpoint() {
        return ServerLifecycleListener.getClient().create(LearnerEndpointSBA.class);
    }

    @Override
    protected ProceduralExperimentOutput createExperimentWithWrongType(EQOConfig config)
            throws IOException, FormatException {
        var endpoint = ServerLifecycleListener.getClient().create(LearnerEndpointDFA.class);
        var experiment = endpoint.createExperiment(new LearnerExperimentInput(DFALearnerTest.MODEL,
                                                                              DFALearnerTest.FORMAT,
                                                                              config));
        return new ProceduralExperimentOutput(experiment.id(),
                                              new ProceduralInputs(experiment.alphabet().symbols().subList(0, 1),
                                                                   experiment.alphabet().symbols().subList(1, 2),
                                                                   "R"));
    }

    @Override
    protected ProceduralExperimentOutput createExperimentWithWrongKind(EQOConfig config)
            throws IOException, FormatException {
        var endpoint = ServerLifecycleListener.getClient().create(RunnerEndpoint.class);
        var experiment =
                endpoint.createExperiment(new RunnerExperimentInput(Type.SBA, MODEL, FORMAT, Learner.TTT, config));
        return new ProceduralExperimentOutput(experiment,
                                              new ProceduralInputs((ProceduralInputAlphabet<String>) DATA.alphabet));
    }

    @Override
    protected SBASpecification getPayload(String model) {
        return SBASpecification.fromSBA(DATA.model, DATA.alphabet);
    }

    @Override
    protected Experiment<SBA<?, String>, String, ?> buildExperiment(ProceduralExperimentOutput experiment,
                                                                    Learner learner) {
        var endpoint = getLearnerEndpoint();
        var alphabet = experiment.alphabet().toAlphabet();
        var mqo = new AccMQO(endpoint, experiment.id());
        var l = LearnerFactory.<String>getSBALearner(learner).constructLearner(alphabet, mqo);
        return new Experiment<>(l, new EQO(endpoint, experiment), alphabet);
    }

    @Override
    protected boolean checkEquivalence(SBA<?, String> hypothesis, ProceduralInputAlphabet<String> inputs) {
        return SBAs.testEquivalence(DATA.model, hypothesis, inputs);
    }

    @Override
    protected EQOConfig buildLearningConfig() {
        var eqos = Collections.singletonList(EQOracle.SAMPLE);
        var eqoParams = new EQOParams();
        eqoParams.samples = new Samples();
        eqoParams.samples.samples = Arrays.asList("F a F G c R R a R",
                                                  "F b a R",
                                                  "F a F R b",
                                                  "F b F R b R",
                                                  "F G c R F R b R",
                                                  "F G a c R R",
                                                  "F G c G c R F R R R",
                                                  "F G F R G c R c R R");
        eqoParams.samples.split = " ";

        return new EQOConfig(eqos, eqoParams);
    }

    private static final class EQO implements EquivalenceOracle<SBA<?, String>, String, Boolean> {

        private final LearnerEndpointSBA endpoint;
        private final ProceduralExperimentOutput experiment;

        private EQO(LearnerEndpointSBA endpoint, ProceduralExperimentOutput experiment) {
            this.endpoint = endpoint;
            this.experiment = experiment;
        }

        @Override
        public @Nullable DefaultQuery<String, Boolean> findCounterExample(SBA<?, String> hypothesis,
                                                                          Collection<? extends String> collection) {
            var response =
                    endpoint.findCounterExample(experiment.id(), SBASpecification.fromSBA(hypothesis, collection));
            if (response == null) {
                return null;
            } else {
                Assert.assertNotEquals(response.output(), hypothesis.computeOutput(response.input()));
                return new DefaultQuery<>(Word.fromList(response.input()), response.output());
            }
        }
    }

}
