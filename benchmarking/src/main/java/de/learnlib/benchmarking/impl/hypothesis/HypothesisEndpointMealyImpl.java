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
package de.learnlib.benchmarking.impl.hypothesis;

import java.io.IOException;

import de.learnlib.benchmarking.api.HypothesisEndpointMealy;
import de.learnlib.benchmarking.entity.AbstractDBExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.service.ModelServiceMealy;
import de.learnlib.factory.option.Type;
import io.avaje.http.api.Controller;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.model.MealySpecification;
import net.automatalib.util.automaton.Automata;

@Controller
public class HypothesisEndpointMealyImpl extends HypothesisEndpointImpl implements HypothesisEndpointMealy {

    private final ModelServiceMealy modelService;

    public HypothesisEndpointMealyImpl(Provider<EntityManager> em, ModelServiceMealy modelService) {
        super(em, Type.MEALY);
        this.modelService = modelService;
    }

    @Override
    @Transactional
    public MealySpecification getHypothesis(long id) throws IOException, FormatException {
        return modelService.hypToSpec(getExperiment(id));
    }

    @Override
    @Transactional
    public boolean testEquivalence(long id, MealySpecification hypothesis) throws IOException, FormatException {
        final AbstractDBExperiment experiment = getExperiment(id);
        final MealyMachine<?, String, ?, String> sul = modelService.readFromPath(experiment);
        final MealyMachine<?, String, ?, String> mealy = hypothesis.toMealy().model;
        return Automata.testEquivalence(sul, mealy, hypothesis.inputs().symbols());
    }
}
