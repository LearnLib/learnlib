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

import de.learnlib.benchmarking.dto.AcceptorCounterexampleOutput;
import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import de.learnlib.benchmarking.util.service.AbstractModelService;
import de.learnlib.factory.option.Type;
import de.learnlib.query.DefaultQuery;
import io.avaje.jsonb.JsonType;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.concept.SuffixOutput;
import net.automatalib.ts.simple.SimpleTS;

public abstract class AbstractAcceptorLearnerEndpoint<M extends SimpleTS<?, String> & SuffixOutput<String, Boolean>, IN, EXPOUT extends ExperimentOutput>
        extends AbstractLearnerEndpoint<M, Boolean, IN, Boolean, AcceptorCounterexampleOutput, EXPOUT> {

    public AbstractAcceptorLearnerEndpoint(Provider<EntityManager> entityManager,
                                           AbstractModelService<M, Boolean, ?, ?, ?> modelService,
                                           JsonType<EQOConfig> eqoSerializer,
                                           JsonType<IN> alphabetSerializer,
                                           Type type) {
        super(entityManager, modelService, eqoSerializer, alphabetSerializer, type);
    }

    @Override
    protected Boolean toMQOutput(Boolean out) {
        return out;
    }

    @Override
    protected AcceptorCounterexampleOutput toEQOutput(DefaultQuery<String, Boolean> out) {
        return new AcceptorCounterexampleOutput(out.getInput().asList(), out.getOutput());
    }

}
