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
import de.learnlib.benchmarking.api.LearnerEndpointVPA;
import de.learnlib.benchmarking.api.RunnerEndpoint;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.experiment.input.LearnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.input.RunnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.VisiblyExperimentOutput;
import de.learnlib.benchmarking.util.service.ModelServiceVPA;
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
import net.automatalib.alphabet.VPAlphabet;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.json.model.OneSEVPASpecification;
import net.automatalib.serialization.json.model.input.VPAInputs;
import net.automatalib.util.automaton.vpa.OneSEVPAs;
import net.automatalib.word.Word;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.testng.Assert;
import org.testng.annotations.Factory;

public class VPALearnerTest
        extends AbstractLearnerTest<OneSEVPA<?, String>, OneSEVPASpecification, VPAlphabet<String>, VisiblyExperimentOutput> {

    public static final String MODEL = "vpa/palindrome.json";
    public static final Format FORMAT = Format.JSON;
    public static final InputModelData<String, ? extends OneSEVPA<?, String>> DATA;

    static {
        try {
            DATA = ModelServiceVPA.readVPA(MODEL, FORMAT);
        } catch (IOException | FormatException e) {
            throw new RuntimeException(e);
        }
    }

    @Factory(dataProviderClass = Util.class, dataProvider = "validVPALearners")
    public VPALearnerTest(Learner learner) {
        super(learner, MODEL, FORMAT, (VPAlphabet<String>) DATA.alphabet);
    }

    @Override
    protected LearnerEndpointVPA getLearnerEndpoint() {
        return ServerLifecycleListener.getClient().create(LearnerEndpointVPA.class);
    }

    @Override
    protected VisiblyExperimentOutput createExperimentWithWrongType(EQOConfig config)
            throws IOException, FormatException {
        var endpoint = ServerLifecycleListener.getClient().create(LearnerEndpointDFA.class);
        var experiment = endpoint.createExperiment(new LearnerExperimentInput(DFALearnerTest.MODEL,
                                                                              DFALearnerTest.FORMAT,
                                                                              config));
        return new VisiblyExperimentOutput(experiment.id(),
                                           new VPAInputs(experiment.alphabet().symbols().subList(0, 1),
                                                         experiment.alphabet().symbols().subList(1, 2),
                                                         Collections.singletonList("R")));
    }

    @Override
    protected VisiblyExperimentOutput createExperimentWithWrongKind(EQOConfig config)
            throws IOException, FormatException {
        var endpoint = ServerLifecycleListener.getClient().create(RunnerEndpoint.class);
        var experiment =
                endpoint.createExperiment(new RunnerExperimentInput(Type.VPA, MODEL, FORMAT, Learner.TTT, config));
        return new VisiblyExperimentOutput(experiment, new VPAInputs((VPAlphabet<String>) DATA.alphabet));
    }

    @Override
    protected OneSEVPASpecification getPayload(String model) {
        return OneSEVPASpecification.fromOneSEVPA(DATA.model, DATA.alphabet);
    }

    @Override
    protected Experiment<OneSEVPA<?, String>, String, ?> buildExperiment(VisiblyExperimentOutput experiment,
                                                                         Learner learner) {
        var endpoint = getLearnerEndpoint();
        var alphabet = experiment.alphabet().toAlphabet();
        var mqo = new AccMQO(endpoint, experiment.id());
        var l = LearnerFactory.<String>getVPALearner(learner).constructLearner(alphabet, mqo);
        return new Experiment<>(l, new EQO(endpoint, experiment), alphabet);
    }

    @Override
    protected boolean checkEquivalence(OneSEVPA<?, String> hypothesis, VPAlphabet<String> inputs) {
        Word<String> separatingWord = OneSEVPAs.findSeparatingWord(DATA.model, hypothesis, inputs);
        return separatingWord == null;
    }

    @Override
    protected EQOConfig buildLearningConfig() {
        var eqos = Collections.singletonList(EQOracle.SAMPLE);
        var eqoParams = new EQOParams();
        eqoParams.samples = new Samples();
        eqoParams.samples.samples = Arrays.asList("F a F G c R R a R",
                                                  "F b a R",
                                                  "F a F F R",
                                                  "F a F R R",
                                                  "F b F R b R",
                                                  "F G a c R R",
                                                  "F G c R F R b R",
                                                  "F G c G c R c R R",
                                                  "F G c G c R F R R R",
                                                  "F G F R G c R c R R",
                                                  "F G c G c R c G c R c R R");
        eqoParams.samples.split = " ";

        return new EQOConfig(eqos, eqoParams);
    }

    private static final class EQO implements EquivalenceOracle<OneSEVPA<?, String>, String, Boolean> {

        private final LearnerEndpointVPA endpoint;
        private final VisiblyExperimentOutput experiment;

        private EQO(LearnerEndpointVPA endpoint, VisiblyExperimentOutput experiment) {
            this.endpoint = endpoint;
            this.experiment = experiment;
        }

        @Override
        public @Nullable DefaultQuery<String, Boolean> findCounterExample(OneSEVPA<?, String> hypothesis,
                                                                          Collection<? extends String> collection) {
            var response = endpoint.findCounterExample(experiment.id(),
                                                       OneSEVPASpecification.fromOneSEVPA(hypothesis, collection));
            if (response == null) {
                return null;
            } else {
                Assert.assertNotEquals(response.output(), hypothesis.computeOutput(response.input()));
                return new DefaultQuery<>(Word.fromList(response.input()), response.output());
            }
        }
    }

}
