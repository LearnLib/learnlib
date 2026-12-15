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
package de.learnlib.benchmarking.impl.learner;

import java.io.IOException;
import java.util.List;

import de.learnlib.benchmarking.api.LearnerEndpointVPA;
import de.learnlib.benchmarking.dto.AcceptorCounterexampleOutput;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.experiment.input.LearnerExperimentInput;
import de.learnlib.benchmarking.dto.experiment.output.VisiblyExperimentOutput;
import de.learnlib.benchmarking.entity.DBLearnerExperiment;
import de.learnlib.benchmarking.util.filter.Transactional;
import de.learnlib.benchmarking.util.service.ModelServiceVPA;
import de.learnlib.factory.option.Type;
import io.avaje.http.api.Controller;
import io.avaje.jsonb.JsonType;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.model.OneSEVPASpecification;
import net.automatalib.serialization.json.model.input.VPAInputs;
import org.checkerframework.checker.nullness.qual.Nullable;

@Controller
public class LearnerEndpointVPAImpl
        extends AbstractAcceptorLearnerEndpoint<OneSEVPA<?, String>, VPAInputs, VisiblyExperimentOutput>
        implements LearnerEndpointVPA {

    private final Provider<EntityManager> entityManager;
    private final ModelServiceVPA modelServiceVPA;

    public LearnerEndpointVPAImpl(Provider<EntityManager> em,
                                  JsonType<EQOConfig> eqoSerializer,
                                  JsonType<VPAInputs> alphabetSerializer,
                                  ModelServiceVPA modelServiceVPA) {
        super(em, modelServiceVPA, eqoSerializer, alphabetSerializer, Type.VPA);
        this.entityManager = em;
        this.modelServiceVPA = modelServiceVPA;
    }

    @Override
    protected VisiblyExperimentOutput toExperimentOutput(long id, VPAInputs alphabet) {
        return new VisiblyExperimentOutput(id, alphabet);
    }

    @Override
    @Transactional
    public VisiblyExperimentOutput createExperiment(LearnerExperimentInput data) throws IOException, FormatException {
        final VPAInputs inputs = modelServiceVPA.getInputs(data.model(), data.format());
        return super.createExperiment(data, inputs);
    }

    @Override
    @Transactional
    public List<Boolean> answerQueries(long id, List<List<String>> queries) {
        return super.answerQueries(entityManager.get().find(DBLearnerExperiment.class, id), queries);
    }

    @Override
    @Transactional
    public @Nullable AcceptorCounterexampleOutput findCounterExample(long id, OneSEVPASpecification hypothesis) {
        return super.findCounterExample(entityManager.get().find(DBLearnerExperiment.class, id),
                                        hypothesis.toOneSEVPA());
    }
}
