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
package de.learnlib.benchmarking.util.statistic;

import java.util.Collection;

import de.learnlib.oracle.EquivalenceOracle;
import de.learnlib.query.DefaultQuery;
import lombok.Getter;
import net.automatalib.automaton.concept.SuffixOutput;
import org.checkerframework.checker.nullness.qual.Nullable;

@Getter
public class SimCountEQOracle<M extends SuffixOutput<I, D>, I, D> implements EquivalenceOracle<M, I, D> {

    private final EquivalenceOracle<M, I, D> delegate;
    private int numberOfCounterexamples;

    public SimCountEQOracle(EquivalenceOracle<M, I, D> delegate) {
        this.delegate = delegate;
    }

    @Override
    public @Nullable DefaultQuery<I, D> findCounterExample(M hypothesis, Collection<? extends I> inputs) {
        final DefaultQuery<I, D> ce = delegate.findCounterExample(hypothesis, inputs);

        if (ce != null) {
            numberOfCounterexamples++;
        }

        return ce;
    }
}
