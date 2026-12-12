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
import de.learnlib.benchmarking.api.LearnerEndpointSPA;
import de.learnlib.benchmarking.api.LearnerEndpointSPMM;
import de.learnlib.benchmarking.api.RunnerEndpoint;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.experiment.input.LearnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.input.RunnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import de.learnlib.benchmarking.dto.experiment.output.ProceduralExperimentOutput;
import de.learnlib.benchmarking.util.service.ModelServiceSPMM;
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
import net.automatalib.automaton.procedural.SPMM;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.json.model.SPMMSpecification;
import net.automatalib.serialization.json.model.input.ProceduralInputs;
import net.automatalib.util.automaton.procedural.SPMMs;
import net.automatalib.word.Word;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Factory;

public class SPMMLearnerTest
        extends AbstractLearnerTest<SPMM<?, String, ?, String>, SPMMSpecification, ProceduralInputAlphabet<String>, ProceduralExperimentOutput> {

    public static final String MODEL = "spmm/palindrome.json";
    public static final Format FORMAT = Format.JSON;
    public static final InputModelData<String, ? extends SPMM<?, String, ?, String>> DATA;

    static {
        try {
            DATA = ModelServiceSPMM.readSPMM(MODEL, FORMAT);
        } catch (IOException | FormatException e) {
            throw new RuntimeException(e);
        }
    }

    @Factory(dataProviderClass = Util.class, dataProvider = "validSPMMLearners")
    public SPMMLearnerTest(Learner learner) {
        super(learner, MODEL, FORMAT, (ProceduralInputAlphabet<String>) DATA.alphabet);
    }

    @BeforeClass
    public void beforeClass() {
        Assert.assertTrue(SPMMs.isValid(DATA.model));
    }

    @Override
    protected LearnerEndpointSPMM getLearnerEndpoint() {
        return ServerLifecycleListener.getClient().create(LearnerEndpointSPMM.class);
    }

    @Override
    protected ProceduralExperimentOutput createExperimentWithWrongType(EQOConfig config)
            throws IOException, FormatException {
        var endpoint = ServerLifecycleListener.getClient().create(LearnerEndpointSPA.class);
        return endpoint.createExperiment(new LearnerExperimentInput(SPALearnerTest.MODEL,
                                                                    SPALearnerTest.FORMAT,
                                                                    config));
    }

    @Override
    protected ProceduralExperimentOutput createExperimentWithWrongKind(EQOConfig config)
            throws IOException, FormatException {
        var endpoint = ServerLifecycleListener.getClient().create(RunnerEndpoint.class);
        var experiment =
                endpoint.createExperiment(new RunnerExperimentInput(Type.SPMM, MODEL, FORMAT, Learner.TTT, config));
        return new ProceduralExperimentOutput(experiment,
                                              new ProceduralInputs((ProceduralInputAlphabet<String>) DATA.alphabet));
    }

    @Override
    protected SPMMSpecification getPayload(String model) {
        return SPMMSpecification.fromSPMM(DATA.model, DATA.alphabet);
    }

    @Override
    protected Experiment<SPMM<?, String, ?, String>, String, ?> buildExperiment(ProceduralExperimentOutput experiment,
                                                                                Learner learner) {
        var endpoint = getLearnerEndpoint();
        var alphabet = experiment.alphabet().toAlphabet();
        var mqo = new TransMQO(endpoint, experiment.id());
        var l = LearnerFactory.<String>getSPMMLearner(learner).constructLearner(alphabet, mqo);
        return new Experiment<>(l, new EQO(endpoint, experiment), alphabet);
    }

    @Override
    protected boolean checkEquivalence(SPMM<?, String, ?, String> hypothesis, ProceduralInputAlphabet<String> inputs) {
        return SPMMs.testEquivalence(hypothesis, DATA.model, inputs);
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

    private static final class EQO implements EquivalenceOracle<SPMM<?, String, ?, String>, String, Word<String>> {

        private final LearnerEndpointSPMM endpoint;
        private final ExperimentOutput experiment;

        private EQO(LearnerEndpointSPMM endpoint, ExperimentOutput experiment) {
            this.endpoint = endpoint;
            this.experiment = experiment;
        }

        @Override
        public @Nullable DefaultQuery<String, Word<String>> findCounterExample(SPMM<?, String, ?, String> hypothesis,
                                                                               Collection<? extends String> collection) {
            var response =
                    endpoint.findCounterExample(experiment.id(), SPMMSpecification.fromSPMM(hypothesis, collection));
            if (response == null) {
                return null;
            } else {
                Assert.assertNotEquals(response.output(), hypothesis.computeOutput(response.input()));
                return new DefaultQuery<>(Word.epsilon(),
                                          Word.fromList(response.input()),
                                          Word.fromList(response.output()));
            }
        }
    }

}
