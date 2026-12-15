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
package de.learnlib.benchmarking.impl.tester;

import java.io.IOException;
import java.util.List;

import de.learnlib.benchmarking.api.TesterEndpointMealy;
import de.learnlib.benchmarking.dto.TransducerCounterexampleOutput;
import de.learnlib.benchmarking.dto.experiment.input.TesterExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.RegularExperimentOutput;
import de.learnlib.benchmarking.entity.DBTesterExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.runner.RunnerManager;
import de.learnlib.benchmarking.util.service.ModelServiceMealy;
import de.learnlib.factory.option.Type;
import de.learnlib.query.DefaultQuery;
import io.avaje.http.api.Controller;
import io.avaje.jsonb.JsonType;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.model.MealySpecification;
import net.automatalib.serialization.json.model.input.RegularInputs;
import net.automatalib.word.Word;
import org.checkerframework.checker.nullness.qual.Nullable;

@Controller
@SuppressWarnings("PMD.TestClassWithoutTestCases") // not a test class
public class TesterEndpointMealyImpl
        extends AbstractTesterEndpoint<MealyMachine<?, String, ?, String>, Word<String>, TransducerCounterexampleOutput, MealySpecification, RegularInputs, RegularExperimentOutput>
        implements TesterEndpointMealy {

    private final Provider<EntityManager> entityManager;
    private final ModelServiceMealy modelServiceMealy;

    public TesterEndpointMealyImpl(Provider<EntityManager> em,
                                   ModelServiceMealy modelServiceMealy,
                                   RunnerManager runnerManager,
                                   JsonType<RegularInputs> alphabetSerializer) {
        super(em, runnerManager, modelServiceMealy, alphabetSerializer, Type.MEALY);
        this.entityManager = em;
        this.modelServiceMealy = modelServiceMealy;
    }

    @Override
    protected TransducerCounterexampleOutput toEQOutput(DefaultQuery<String, Word<String>> query) {
        return new TransducerCounterexampleOutput(query.getInput().asList(), query.getOutput().asList());
    }

    @Override
    protected RegularExperimentOutput toExperimentOutput(long id, RegularInputs alphabet) {
        return new RegularExperimentOutput(id, alphabet);
    }

    @Override
    @Transactional
    public RegularExperimentOutput createExperiment(TesterExperimentInput data) throws IOException, FormatException {
        final RegularInputs inputs = modelServiceMealy.getInputs(data.model(), data.format());
        return super.createExperiment(data, inputs);
    }

    @Override
    @Transactional
    public @Nullable TransducerCounterexampleOutput checkForCounterexamples(long id, List<List<String>> testQueries)
            throws IOException, FormatException {
        return super.checkForCounterexamples(entityManager.get().find(DBTesterExperiment.class, id), testQueries);
    }
}
