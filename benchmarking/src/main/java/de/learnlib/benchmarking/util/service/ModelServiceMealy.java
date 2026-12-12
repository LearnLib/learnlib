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
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.serialization.json.model.MealySpecification;
import net.automatalib.serialization.json.model.input.RegularInputs;
import net.automatalib.util.automaton.Automata;
import net.automatalib.word.Word;

@Singleton
public class ModelServiceMealy
        extends AbstractModelService<MealyMachine<?, String, ?, String>, Word<String>, Alphabet<String>, RegularInputs, MealySpecification> {

    private final JsonType<RegularInputs> alphabetParser;
    private final JsonType<MealySpecification> hypothesisParser;

    public ModelServiceMealy(JsonType<RegularInputs> alphabetParser, JsonType<MealySpecification> hypothesisParser) {
        this.alphabetParser = alphabetParser;
        this.hypothesisParser = hypothesisParser;
    }

    @Override
    public MealySpecification hypToSpec(MealyMachine<?, String, ?, String> hyp, Alphabet<String> alphabet) {
        return MealySpecification.fromMealy(hyp, alphabet);
    }

    @Override
    public String hypToJson(MealyMachine<?, String, ?, String> hyp, Alphabet<String> alphabet) {
        return hypothesisParser.toJson(hypToSpec(hyp, alphabet));
    }

    @Override
    public MealySpecification jsonToSpec(String json) {
        return hypothesisParser.fromJson(json);
    }

    @Override
    public EquivalenceOracle<MealyMachine<?, String, ?, String>, String, Word<String>> getEQO(EQOConfig eqoConfig,
                                                                                              MembershipOracle<String, Word<String>> mqo) {
        return EQOFactory.getRegularOutputOracles(eqoConfig.oracles(),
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
                               LearnerFactory.getMealyLearner(learner),
                               this::hypToJson);
    }

    @Override
    public Constructor<Alphabet<String>, MealyMachine<?, String, ?, String>, String, Word<String>, MembershipOracle<String, Word<String>>> getLearnerConstructor(
            Learner learner) {
        return LearnerFactory.getMealyLearner(learner);
    }

    @Override
    protected Alphabet<String> getAlphabet(AbstractDBExperiment experiment) {
        return alphabetParser.fromJson(experiment.getAlphabetAsJson()).toAlphabet();
    }

    @Override
    public RegularInputs getInputs(String model, Format format) throws IOException, FormatException {
        return new RegularInputs(readMealy(model, format).alphabet);
    }

    @Override
    protected boolean testEquivalence(MealyMachine<?, String, ?, String> sul,
                                      MealyMachine<?, String, ?, String> hyp,
                                      Alphabet<String> inputs) {
        return Automata.testEquivalence(sul, hyp, inputs);
    }

    @Override
    protected InputModelDeserializer<String, MealyMachine<?, String, ?, String>> getDeserializer(Format format) {
        return getParser(format);
    }

    public static InputModelData<String, ? extends MealyMachine<?, String, ?, String>> readMealy(String path,
                                                                                                 Format format)
            throws IOException, FormatException {
        return getParser(format).readModel(ROOT.resolve(path).toFile());
    }

    private static InputModelDeserializer<String, MealyMachine<?, String, ?, String>> getParser(Format format) {
        return ParserFactory.getMealyDeserializer(format);
    }

}
