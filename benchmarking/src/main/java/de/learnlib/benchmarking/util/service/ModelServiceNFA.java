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
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.serialization.json.model.NFASpecification;
import net.automatalib.serialization.json.model.input.RegularInputs;
import net.automatalib.util.automaton.Automata;
import net.automatalib.util.automaton.fsa.NFAs;

@Singleton
public class ModelServiceNFA
        extends AbstractModelService<NFA<?, String>, Boolean, Alphabet<String>, RegularInputs, NFASpecification> {

    private final JsonType<RegularInputs> alphabetParser;
    private final JsonType<NFASpecification> hypothesisParser;

    public ModelServiceNFA(JsonType<RegularInputs> alphabetParser, JsonType<NFASpecification> hypothesisParser) {
        this.alphabetParser = alphabetParser;
        this.hypothesisParser = hypothesisParser;
    }

    @Override
    public NFASpecification hypToSpec(NFA<?, String> hyp, Alphabet<String> alphabet) {
        return NFASpecification.fromNFA(hyp, alphabet);
    }

    @Override
    public String hypToJson(NFA<?, String> hyp, Alphabet<String> alphabet) {
        return hypothesisParser.toJson(hypToSpec(hyp, alphabet));
    }

    @Override
    public NFASpecification jsonToSpec(String json) {
        return hypothesisParser.fromJson(json);
    }

    @Override
    public EquivalenceOracle<NFA<?, String>, String, Boolean> getEQO(EQOConfig eqoConfig,
                                                                     MembershipOracle<String, Boolean> mqo) {
        return EQOFactory.getNFAOracles(eqoConfig.oracles(), eqoConfig.params(), mqo, new DummySerializer<>());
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
                               LearnerFactory.getNFALearner(learner),
                               this::hypToJson);
    }

    @Override
    public Constructor<Alphabet<String>, NFA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> getLearnerConstructor(
            Learner learner) {
        return LearnerFactory.getNFALearner(learner);
    }

    @Override
    protected Alphabet<String> getAlphabet(AbstractDBExperiment experiment) {
        return alphabetParser.fromJson(experiment.getAlphabetAsJson()).toAlphabet();
    }

    @Override
    public RegularInputs getInputs(String model, Format format) throws IOException, FormatException {
        return new RegularInputs(readNFA(model, format).alphabet);
    }

    @Override
    protected boolean testEquivalence(NFA<?, String> sul, NFA<?, String> hyp, Alphabet<String> inputs) {
        return Automata.testEquivalence(NFAs.determinize(sul, inputs), NFAs.determinize(hyp, inputs), inputs);
    }

    @Override
    protected InputModelDeserializer<String, NFA<?, String>> getDeserializer(Format format) {
        return getParser(format);
    }

    public static InputModelData<String, ? extends NFA<?, String>> readNFA(String path, Format format)
            throws IOException, FormatException {
        return getParser(format).readModel(ROOT.resolve(path).toFile());
    }

    private static InputModelDeserializer<String, NFA<?, String>> getParser(Format format) {
        return ParserFactory.getNFADeserializer(format);
    }
}
