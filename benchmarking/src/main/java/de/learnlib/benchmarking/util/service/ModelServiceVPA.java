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
import net.automatalib.alphabet.VPAlphabet;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.serialization.json.model.OneSEVPASpecification;
import net.automatalib.serialization.json.model.input.VPAInputs;
import net.automatalib.util.automaton.vpa.OneSEVPAs;

@Singleton
public class ModelServiceVPA
        extends AbstractModelService<OneSEVPA<?, String>, Boolean, VPAlphabet<String>, VPAInputs, OneSEVPASpecification> {

    private final JsonType<VPAInputs> alphabetParser;
    private final JsonType<OneSEVPASpecification> hypothesisParser;

    public ModelServiceVPA(JsonType<VPAInputs> alphabetParser, JsonType<OneSEVPASpecification> hypothesisParser) {
        this.alphabetParser = alphabetParser;
        this.hypothesisParser = hypothesisParser;
    }

    @Override
    public OneSEVPASpecification hypToSpec(OneSEVPA<?, String> hyp, VPAlphabet<String> alphabet) {
        return OneSEVPASpecification.fromOneSEVPA(hyp, alphabet);
    }

    @Override
    public String hypToJson(OneSEVPA<?, String> hyp, VPAlphabet<String> alphabet) {
        return hypothesisParser.toJson(hypToSpec(hyp, alphabet));
    }

    @Override
    public OneSEVPASpecification jsonToSpec(String json) {
        return hypothesisParser.fromJson(json);
    }

    @Override
    public EquivalenceOracle<OneSEVPA<?, String>, String, Boolean> getEQO(EQOConfig eqoConfig,
                                                                          MembershipOracle<String, Boolean> mqo) {
        return EQOFactory.getVPAOracles(eqoConfig.oracles(), eqoConfig.params(), mqo, new DummySerializer<>());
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
                               LearnerFactory.getVPALearner(learner),
                               this::hypToJson);
    }

    @Override
    public Constructor<VPAlphabet<String>, OneSEVPA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> getLearnerConstructor(
            Learner learner) {
        return LearnerFactory.getVPALearner(learner);
    }

    @Override
    protected VPAlphabet<String> getAlphabet(AbstractDBExperiment experiment) {
        return alphabetParser.fromJson(experiment.getAlphabetAsJson()).toAlphabet();
    }

    @Override
    public VPAInputs getInputs(String model, Format format) throws IOException, FormatException {
        return new VPAInputs((VPAlphabet<String>) readVPA(model, format).alphabet);
    }

    @Override
    protected boolean testEquivalence(OneSEVPA<?, String> sul, OneSEVPA<?, String> hyp, VPAlphabet<String> inputs) {
        return OneSEVPAs.testEquivalence(sul, hyp, inputs);
    }

    @Override
    protected InputModelDeserializer<String, OneSEVPA<?, String>> getDeserializer(Format format) {
        return getParser(format);
    }

    public static InputModelData<String, ? extends OneSEVPA<?, String>> readVPA(String path, Format format)
            throws IOException, FormatException {
        return getParser(format).readModel(ROOT.resolve(path).toFile());
    }

    private static InputModelDeserializer<String, OneSEVPA<?, String>> getParser(Format format) {
        return ParserFactory.getVPADeserializer(format);
    }
}
