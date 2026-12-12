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
import java.util.Collection;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.Util;
import de.learnlib.benchmarking.api.LearnerEndpointDFA;
import de.learnlib.benchmarking.api.LearnerEndpointMealy;
import de.learnlib.benchmarking.api.TesterEndpointMealy;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.experiment.input.LearnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.input.TesterExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.RegularExperimentOutput;
import de.learnlib.benchmarking.util.service.ModelServiceMealy;
import de.learnlib.factory.LearnerFactory;
import de.learnlib.factory.option.Format;
import de.learnlib.factory.option.Learner;
import de.learnlib.oracle.EquivalenceOracle.MealyEquivalenceOracle;
import de.learnlib.query.DefaultQuery;
import de.learnlib.util.Experiment;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.json.model.MealySpecification;
import net.automatalib.util.automaton.Automata;
import net.automatalib.word.Word;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.testng.Assert;
import org.testng.annotations.Factory;

public class MealyLearnerTest
        extends AbstractLearnerTest<MealyMachine<?, String, ?, String>, MealySpecification, Alphabet<String>, RegularExperimentOutput> {

    public static final String MODEL = "mealy/CoffeeMealyMachine.dot";
    public static final Format FORMAT = Format.DOT;
    public static final InputModelData<String, ? extends MealyMachine<?, String, ?, String>> DATA;

    static {
        try {
            DATA = ModelServiceMealy.readMealy(MODEL, FORMAT);
        } catch (IOException | FormatException e) {
            throw new RuntimeException(e);
        }
    }

    @Factory(dataProviderClass = Util.class, dataProvider = "validMealyLearners")
    public MealyLearnerTest(Learner learner) {
        super(learner, MODEL, FORMAT, DATA.alphabet);
    }

    @Override
    protected LearnerEndpointMealy getLearnerEndpoint() {
        return ServerLifecycleListener.getClient().create(LearnerEndpointMealy.class);
    }

    @Override
    protected RegularExperimentOutput createExperimentWithWrongType(EQOConfig config)
            throws IOException, FormatException {
        var endpoint = ServerLifecycleListener.getClient().create(LearnerEndpointDFA.class);
        return endpoint.createExperiment(new LearnerExperimentInput(DFALearnerTest.MODEL, FORMAT, config));
    }

    @Override
    protected RegularExperimentOutput createExperimentWithWrongKind(EQOConfig config)
            throws IOException, FormatException {
        var endpoint = ServerLifecycleListener.getClient().create(TesterEndpointMealy.class);
        return endpoint.createExperiment(new TesterExperimentInput(MODEL, FORMAT, Learner.TTT));
    }

    @Override
    protected MealySpecification getPayload(String model) {
        return MealySpecification.fromMealy(DATA.model, DATA.alphabet);
    }

    @Override
    protected Experiment<MealyMachine<?, String, ?, String>, String, ?> buildExperiment(RegularExperimentOutput experiment,
                                                                                        Learner learner) {
        var endpoint = getLearnerEndpoint();
        var alphabet = experiment.alphabet().toAlphabet();
        var mqo = new TransMQO(endpoint, experiment.id());
        var l = LearnerFactory.<String, String>getMealyLearner(learner).constructLearner(alphabet, mqo);
        return new Experiment<>(l, new EQO(endpoint, experiment), alphabet);
    }

    @Override
    protected boolean checkEquivalence(MealyMachine<?, String, ?, String> hypothesis, Alphabet<String> inputs) {
        return Automata.testEquivalence(hypothesis, DATA.model, inputs);
    }

    private static final class EQO implements MealyEquivalenceOracle<String, String> {

        private final LearnerEndpointMealy endpoint;
        private final RegularExperimentOutput experiment;

        private EQO(LearnerEndpointMealy endpoint, RegularExperimentOutput experiment) {
            this.endpoint = endpoint;
            this.experiment = experiment;
        }

        @Override
        public @Nullable DefaultQuery<String, Word<String>> findCounterExample(MealyMachine<?, String, ?, String> hypothesis,
                                                                               Collection<? extends String> collection) {
            var response =
                    endpoint.findCounterExample(experiment.id(), MealySpecification.fromMealy(hypothesis, collection));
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
