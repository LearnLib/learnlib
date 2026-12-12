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

import de.learnlib.benchmarking.api.HypothesisEndpointSBA;
import de.learnlib.benchmarking.entity.AbstractDBExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.service.ModelServiceSBA;
import de.learnlib.factory.option.Type;
import io.avaje.http.api.Controller;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.procedural.SBA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.model.SBASpecification;
import net.automatalib.util.automaton.procedural.SBAs;

@Controller
public class HypothesisEndpointSBAImpl extends HypothesisEndpointImpl implements HypothesisEndpointSBA {

    private final ModelServiceSBA modelService;

    public HypothesisEndpointSBAImpl(Provider<EntityManager> em, ModelServiceSBA modelService) {
        super(em, Type.SBA);
        this.modelService = modelService;
    }

    @Override
    @Transactional
    public SBASpecification getHypothesis(long id) throws IOException, FormatException {
        return modelService.hypToSpec(getExperiment(id));
    }

    @Override
    @Transactional
    public boolean testEquivalence(long id, SBASpecification hypothesis) throws IOException, FormatException {
        final AbstractDBExperiment experiment = getExperiment(id);
        final SBA<?, String> sul = modelService.readFromPath(experiment);
        final SBA<?, String> sba = hypothesis.toSBA().model;
        return SBAs.testEquivalence(sul, sba, hypothesis.inputs().toAlphabet());
    }
}
