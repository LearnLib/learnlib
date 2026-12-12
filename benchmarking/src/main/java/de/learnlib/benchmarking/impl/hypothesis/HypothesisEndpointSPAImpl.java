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

import de.learnlib.benchmarking.api.HypothesisEndpointSPA;
import de.learnlib.benchmarking.entity.AbstractDBExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.service.ModelServiceSPA;
import de.learnlib.factory.option.Type;
import io.avaje.http.api.Controller;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.procedural.SPA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.model.SPASpecification;
import net.automatalib.util.automaton.procedural.SPAs;

@Controller
public class HypothesisEndpointSPAImpl extends HypothesisEndpointImpl implements HypothesisEndpointSPA {

    private final ModelServiceSPA modelService;

    public HypothesisEndpointSPAImpl(Provider<EntityManager> em, ModelServiceSPA modelService) {
        super(em, Type.SPA);
        this.modelService = modelService;
    }

    @Override
    @Transactional
    public SPASpecification getHypothesis(long id) throws IOException, FormatException {
        return modelService.hypToSpec(getExperiment(id));
    }

    @Override
    @Transactional
    public boolean testEquivalence(long id, SPASpecification hypothesis) throws IOException, FormatException {
        final AbstractDBExperiment experiment = getExperiment(id);
        final SPA<?, String> sul = modelService.readFromPath(experiment);
        final SPA<?, String> spa = hypothesis.toSPA().model;
        return SPAs.testEquivalence(sul, spa, hypothesis.inputs().toAlphabet());
    }
}
