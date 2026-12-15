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

import java.util.List;

import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.dto.TransducerCounterexampleOutput;
import de.learnlib.benchmarking.dto.experiment.output.ExperimentOutput;
import de.learnlib.benchmarking.util.service.AbstractModelService;
import de.learnlib.factory.option.Type;
import de.learnlib.query.DefaultQuery;
import io.avaje.jsonb.JsonType;
import jakarta.inject.Provider;
import jakarta.persistence.EntityManager;
import net.automatalib.automaton.concept.SuffixOutput;
import net.automatalib.ts.simple.SimpleTS;
import net.automatalib.word.Word;

public abstract class AbstractTransducerLearnerEndpoint<M extends SimpleTS<?, String> & SuffixOutput<String, Word<String>>, IN, EXPOUT extends ExperimentOutput>
        extends AbstractLearnerEndpoint<M, Word<String>, IN, List<String>, TransducerCounterexampleOutput, EXPOUT> {

    public AbstractTransducerLearnerEndpoint(Provider<EntityManager> entityManager,
                                             AbstractModelService<M, Word<String>, ?, ?, ?> modelService,
                                             JsonType<EQOConfig> eqoSerializer,
                                             JsonType<IN> alphabetSerializer,
                                             Type type) {
        super(entityManager, modelService, eqoSerializer, alphabetSerializer, type);
    }

    @Override
    protected List<String> toMQOutput(Word<String> out) {
        return out.asList();
    }

    @Override
    protected TransducerCounterexampleOutput toEQOutput(DefaultQuery<String, Word<String>> out) {
        return new TransducerCounterexampleOutput(out.getInput().asList(), out.getOutput().asList());
    }

}
