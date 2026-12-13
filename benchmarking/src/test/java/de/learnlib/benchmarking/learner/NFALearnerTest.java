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
import de.learnlib.benchmarking.api.LearnerEndpointMealy;
import de.learnlib.benchmarking.api.LearnerEndpointNFA;
import de.learnlib.benchmarking.api.TesterEndpointDFA;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.experiment.input.LearnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.input.TesterExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.RegularExperimentOutput;
import de.learnlib.benchmarking.util.service.ModelServiceNFA;
import de.learnlib.factory.LearnerFactory;
import de.learnlib.factory.option.Format;
import de.learnlib.factory.option.Learner;
import de.learnlib.oracle.EquivalenceOracle;
import de.learnlib.oracle.MembershipOracle;
import de.learnlib.util.Experiment;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.json.model.NFASpecification;
import net.automatalib.util.automaton.Automata;
import net.automatalib.util.automaton.fsa.NFAs;
import org.testng.annotations.Factory;

public class NFALearnerTest
        extends AbstractLearnerTest<NFA<?, String>, Boolean, NFASpecification, Alphabet<String>, RegularExperimentOutput> {

    public static final String MODEL = "dfa/AngluinDFA.dot";
    public static final Format FORMAT = Format.DOT;
    public static final InputModelData<String, ? extends NFA<?, String>> DATA;

    static {
        try {
            DATA = ModelServiceNFA.readNFA(MODEL, FORMAT);
        } catch (IOException | FormatException e) {
            throw new RuntimeException(e);
        }
    }

    @Factory(dataProviderClass = Util.class, dataProvider = "validNFALearners")
    public NFALearnerTest(Learner learner) {
        super(learner, MODEL, FORMAT, DATA.alphabet);
    }

    @Override
    protected LearnerEndpointNFA getLearnerEndpoint() {
        return ServerLifecycleListener.getClient().create(LearnerEndpointNFA.class);
    }

    @Override
    protected RegularExperimentOutput createExperimentWithWrongType(EQOConfig config)
            throws IOException, FormatException {
        var endpoint = ServerLifecycleListener.getClient().create(LearnerEndpointMealy.class);
        return endpoint.createExperiment(new LearnerExperimentInput(MealyLearnerTest.MODEL,
                                                                    MealyLearnerTest.FORMAT,
                                                                    config));
    }

    @Override
    protected RegularExperimentOutput createExperimentWithWrongKind(EQOConfig config)
            throws IOException, FormatException {
        var endpoint = ServerLifecycleListener.getClient().create(TesterEndpointDFA.class);
        return endpoint.createExperiment(new TesterExperimentInput(MODEL, FORMAT, Learner.TTT));
    }

    @Override
    protected NFASpecification getPayload(String model) {
        return NFASpecification.fromNFA(DATA.model, DATA.alphabet);
    }

    @Override
    protected CountingMQO<String, Boolean> buildMQO(RegularExperimentOutput experiment) {
        return new AccMQO(getLearnerEndpoint(), experiment.id());
    }

    @Override
    protected CountingEQO<NFA<?, String>, String, Boolean> buildEQO(RegularExperimentOutput experiment) {
        return new EQO(getLearnerEndpoint(), experiment);
    }

    @Override
    protected Experiment<NFA<?, String>, String, ?> buildExperiment(RegularExperimentOutput experiment,
                                                                    Learner learner,
                                                                    MembershipOracle<String, Boolean> mqo,
                                                                    EquivalenceOracle<NFA<?, String>, String, Boolean> eqo) {
        var alphabet = experiment.alphabet().toAlphabet();
        var l = LearnerFactory.<String>getNFALearner(learner).constructLearner(alphabet, mqo);
        return new Experiment<>(l, eqo, alphabet);
    }

    @Override
    protected boolean checkEquivalence(NFA<?, String> hypothesis, Alphabet<String> inputs) {
        return Automata.testEquivalence(NFAs.determinize(hypothesis, inputs),
                                        NFAs.determinize(DATA.model, inputs),
                                        inputs);
    }

    private static final class EQO extends AbstractAccEQO<NFA<?, String>, NFASpecification> {

        private EQO(LearnerEndpointNFA endpoint, RegularExperimentOutput experiment) {
            super(endpoint, experiment.id());
        }

        @Override
        protected NFASpecification toSpec(NFA<?, String> hypothesis, Collection<? extends String> inputs) {
            return NFASpecification.fromNFA(hypothesis, inputs);
        }
    }

}
