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

import de.learnlib.benchmarking.api.HypothesisEndpointVPA;
import de.learnlib.benchmarking.entity.AbstractDBExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.service.ModelServiceVPA;
import de.learnlib.factory.option.Type;
import io.avaje.http.api.Controller;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.model.OneSEVPASpecification;
import net.automatalib.util.automaton.vpa.OneSEVPAs;

@Controller
public class HypothesisEndpointVPAImpl extends HypothesisEndpointImpl implements HypothesisEndpointVPA {

    private final ModelServiceVPA modelService;

    public HypothesisEndpointVPAImpl(Provider<EntityManager> em, ModelServiceVPA modelService) {
        super(em, Type.VPA);
        this.modelService = modelService;
    }

    @Override
    @Transactional
    public OneSEVPASpecification getHypothesis(long id) throws IOException, FormatException {
        return modelService.hypToSpec(getExperiment(id));
    }

    @Override
    @Transactional
    public boolean testEquivalence(long id, OneSEVPASpecification hypothesis) throws IOException, FormatException {
        final AbstractDBExperiment experiment = getExperiment(id);
        final OneSEVPA<?, String> sul = modelService.readFromPath(experiment);
        final OneSEVPA<?, String> vpa = hypothesis.toOneSEVPA().model;
        return OneSEVPAs.testEquivalence(sul, vpa, hypothesis.inputs().toAlphabet());
    }
}
