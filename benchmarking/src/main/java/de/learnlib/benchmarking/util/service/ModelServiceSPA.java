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
import net.automatalib.automaton.procedural.SPA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.serialization.json.model.SPASpecification;
import net.automatalib.serialization.json.model.input.ProceduralInputs;
import net.automatalib.util.automaton.procedural.SPAs;

@Singleton
public class ModelServiceSPA
        extends AbstractModelService<SPA<?, String>, Boolean, ProceduralInputAlphabet<String>, ProceduralInputs, SPASpecification> {

    private final JsonType<ProceduralInputs> alphabetParser;
    private final JsonType<SPASpecification> hypothesisParser;

    public ModelServiceSPA(JsonType<ProceduralInputs> alphabetParser,
                           JsonType<SPASpecification> hypothesisParser) {
        this.alphabetParser = alphabetParser;
        this.hypothesisParser = hypothesisParser;
    }

    @Override
    public SPASpecification hypToSpec(SPA<?, String> hyp, ProceduralInputAlphabet<String> alphabet) {
        return SPASpecification.fromSPA(hyp, alphabet);
    }

    @Override
    public String hypToJson(SPA<?, String> hyp, ProceduralInputAlphabet<String> alphabet) {
        return hypothesisParser.toJson(hypToSpec(hyp, alphabet));
    }

    @Override
    public SPASpecification jsonToSpec(String json) {
        return hypothesisParser.fromJson(json);
    }

    @Override
    public EquivalenceOracle<SPA<?, String>, String, Boolean> getEQO(EQOConfig eqoConfig,
                                                                     MembershipOracle<String, Boolean> mqo) {
        return EQOFactory.getSPAOracles(eqoConfig.oracles(), eqoConfig.params(), mqo, new DummySerializer<>());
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
                               LearnerFactory.getSPALearner(learner),
                               this::hypToJson);
    }

    @Override
    public Constructor<ProceduralInputAlphabet<String>, SPA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> getLearnerConstructor(
            Learner learner) {
        return LearnerFactory.getSPALearner(learner);
    }

    @Override
    protected ProceduralInputAlphabet<String> getAlphabet(AbstractDBExperiment experiment) {
        return alphabetParser.fromJson(experiment.getAlphabetAsJson()).toAlphabet();
    }

    @Override
    public ProceduralInputs getInputs(String model, Format format) throws IOException, FormatException {
        return new ProceduralInputs((ProceduralInputAlphabet<String>) readSPA(model, format).alphabet);
    }

    @Override
    protected boolean testEquivalence(SPA<?, String> sul, SPA<?, String> hyp, ProceduralInputAlphabet<String> inputs) {
        return SPAs.testEquivalence(sul, hyp, inputs);
    }

    @Override
    protected InputModelDeserializer<String, SPA<?, String>> getDeserializer(Format format) {
        return getParser(format);
    }

    public static InputModelData<String, ? extends SPA<?, String>> readSPA(String path, Format format)
            throws IOException, FormatException {
        return getParser(format).readModel(ROOT.resolve(path).toFile());
    }

    private static InputModelDeserializer<String, SPA<?, String>> getParser(Format format) {
        return ParserFactory.getSPADeserializer(format);
    }
}
