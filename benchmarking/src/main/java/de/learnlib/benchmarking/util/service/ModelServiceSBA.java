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
import net.automatalib.alphabet.ProceduralInputAlphabet;
import net.automatalib.automaton.procedural.SBA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.serialization.json.model.SBASpecification;
import net.automatalib.serialization.json.model.input.ProceduralInputs;
import net.automatalib.util.automaton.procedural.SBAs;

@Singleton
public class ModelServiceSBA
        extends AbstractModelService<SBA<?, String>, Boolean, ProceduralInputAlphabet<String>, ProceduralInputs, SBASpecification> {

    private final JsonType<ProceduralInputs> alphabetParser;
    private final JsonType<SBASpecification> hypothesisParser;

    public ModelServiceSBA(JsonType<ProceduralInputs> alphabetParser,
                           JsonType<SBASpecification> hypothesisParser) {
        this.alphabetParser = alphabetParser;
        this.hypothesisParser = hypothesisParser;
    }

    @Override
    public SBASpecification hypToSpec(SBA<?, String> hyp, ProceduralInputAlphabet<String> alphabet) {
        return SBASpecification.fromSBA(hyp, alphabet);
    }

    @Override
    public String hypToJson(SBA<?, String> hyp, ProceduralInputAlphabet<String> alphabet) {
        return hypothesisParser.toJson(hypToSpec(hyp, alphabet));
    }

    @Override
    public SBASpecification jsonToSpec(String json) {
        return hypothesisParser.fromJson(json);
    }

    @Override
    public EquivalenceOracle<SBA<?, String>, String, Boolean> getEQO(EQOConfig eqoConfig,
                                                                     MembershipOracle<String, Boolean> mqo) {
        return EQOFactory.getSBAOracles(eqoConfig.oracles(), eqoConfig.params(), mqo, new DummySerializer<>());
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
                               LearnerFactory.getSBALearner(learner),
                               this::hypToJson);
    }

    @Override
    public Constructor<ProceduralInputAlphabet<String>, SBA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> getLearnerConstructor(
            Learner learner) {
        return LearnerFactory.getSBALearner(learner);
    }

    @Override
    protected ProceduralInputAlphabet<String> getAlphabet(AbstractDBExperiment experiment) {
        return alphabetParser.fromJson(experiment.getAlphabetAsJson()).toAlphabet();
    }

    @Override
    public ProceduralInputs getInputs(String model, Format format) throws IOException, FormatException {
        return new ProceduralInputs((ProceduralInputAlphabet<String>) readSBA(model, format).alphabet);
    }

    @Override
    protected boolean testEquivalence(SBA<?, String> sul, SBA<?, String> hyp, ProceduralInputAlphabet<String> inputs) {
        return SBAs.testEquivalence(sul, hyp, inputs);
    }

    @Override
    protected InputModelDeserializer<String, SBA<?, String>> getDeserializer(Format format) {
        return getParser(format);
    }

    public static InputModelData<String, ? extends SBA<?, String>> readSBA(String path, Format format)
            throws IOException, FormatException {
        return getParser(format).readModel(ROOT.resolve(path).toFile());
    }

    private static InputModelDeserializer<String, SBA<?, String>> getParser(Format format) {
        return ParserFactory.getSBADeserializer(format);
    }
}
