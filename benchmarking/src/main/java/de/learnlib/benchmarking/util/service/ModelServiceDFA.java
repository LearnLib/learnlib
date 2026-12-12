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
package de.learnlib.benchmarking.util.service;

import java.io.IOException;

import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.entity.AbstractDBExperiment;
import de.learnlib.benchmarking.entity.DBRunnerExperiment;
import de.learnlib.benchmarking.util.runner.RunnerJob;
import de.learnlib.factory.EQOFactory;
import de.learnlib.factory.LearnerFactory;
import de.learnlib.factory.ParserFactory;
import de.learnlib.factory.adapter.Constructor;
import de.learnlib.factory.option.Format;
import de.learnlib.factory.option.Learner;
import de.learnlib.oracle.EquivalenceOracle;
import de.learnlib.oracle.MembershipOracle;
import io.avaje.jsonb.JsonType;
import jakarta.inject.Singleton;
import jakarta.persistence.EntityManagerFactory;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.automaton.fsa.DFA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.serialization.json.model.DFASpecification;
import net.automatalib.serialization.json.model.input.RegularInputs;
import net.automatalib.util.automaton.Automata;

@Singleton
public class ModelServiceDFA
        extends AbstractModelService<DFA<?, String>, Boolean, Alphabet<String>, RegularInputs, DFASpecification> {

    private final JsonType<RegularInputs> alphabetParser;
    private final JsonType<DFASpecification> hypothesisParser;

    public ModelServiceDFA(JsonType<RegularInputs> alphabetParser, JsonType<DFASpecification> hypothesisParser) {
        this.alphabetParser = alphabetParser;
        this.hypothesisParser = hypothesisParser;
    }

    @Override
    public DFASpecification hypToSpec(DFA<?, String> hyp, Alphabet<String> alphabet) {
        return DFASpecification.fromDFA(hyp, alphabet);
    }

    @Override
    public String hypToJson(DFA<?, String> hyp, Alphabet<String> alphabet) {
        return hypothesisParser.toJson(hypToSpec(hyp, alphabet));
    }

    @Override
    public DFASpecification jsonToSpec(String json) {
        return hypothesisParser.fromJson(json);
    }

    @Override
    public EquivalenceOracle<DFA<?, String>, String, Boolean> getEQO(EQOConfig eqoConfig,
                                                                     MembershipOracle<String, Boolean> mqo) {
        return EQOFactory.getRegularAcceptorOracles(eqoConfig.oracles(),
                                                    eqoConfig.params(),
                                                    mqo,
                                                    new DummySerializer<>());
    }

    @Override
    public Runnable createExperimentRunner(EntityManagerFactory emf,
                                           DBRunnerExperiment experiment,
                                           EQOConfig eqoConfig,
                                           Learner learner) {
        return new RunnerJob<>(experiment,
                               readFromPath(experiment),
                               getAlphabet(experiment),
                               emf,
                               mqo -> getEQO(eqoConfig, mqo),
                               LearnerFactory.getDFALearner(learner),
                               this::hypToJson);
    }

    @Override
    public Constructor<Alphabet<String>, DFA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> getLearnerConstructor(
            Learner learner) {
        return LearnerFactory.getDFALearner(learner);
    }

    @Override
    protected Alphabet<String> getAlphabet(AbstractDBExperiment experiment) {
        return alphabetParser.fromJson(experiment.getAlphabetAsJson()).toAlphabet();
    }

    @Override
    public RegularInputs getInputs(String model, Format format) throws IOException, FormatException {
        return new RegularInputs(readDFA(model, format).alphabet);
    }

    @Override
    protected boolean testEquivalence(DFA<?, String> sul, DFA<?, String> hyp, Alphabet<String> inputs) {
        return Automata.testEquivalence(sul, hyp, inputs);
    }

    @Override
    protected InputModelDeserializer<String, DFA<?, String>> getDeserializer(Format format) {
        return getParser(format);
    }

    public static InputModelData<String, ? extends DFA<?, String>> readDFA(String path, Format format)
            throws IOException, FormatException {
        return getParser(format).readModel(ROOT.resolve(path).toFile());
    }

    private static InputModelDeserializer<String, DFA<?, String>> getParser(Format format) {
        return ParserFactory.getDFADeserializer(format);
    }

}
