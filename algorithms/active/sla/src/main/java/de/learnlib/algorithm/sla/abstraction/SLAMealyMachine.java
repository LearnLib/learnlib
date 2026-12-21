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
package de.learnlib.algorithm.sla.abstraction;

import java.util.Collection;
import java.util.Map;

import net.automatalib.automaton.transducer.MealyMachine;
import org.checkerframework.checker.nullness.qual.Nullable;

public class SLAMealyMachine<S, I, T, O> implements MealyMachine<S, I, T, O> {

    private final MealyMachine<S, I, T, O> coreModel;
    private final Map<S, TranslationTree<I, O>> stateToMap;

    public SLAMealyMachine(MealyMachine<S, I, T, O> coreModel, Map<S, TranslationTree<I, O>> stateToMap) {
        this.coreModel = coreModel;
        this.stateToMap = stateToMap;
    }

    @Override
    public Collection<S> getStates() {
        return coreModel.getStates();
    }

    @Override
    public O getTransitionOutput(T t) {
        return coreModel.getTransitionOutput(t);
    }

    @Override
    public @Nullable T getTransition(S s, I i) {
        return coreModel.getTransition(s, stateToMap.get(s).getRep(i));
    }

    @Override
    public S getSuccessor(T t) {
        return coreModel.getSuccessor(t);
    }

    @Override
    public @Nullable S getInitialState() {
        return coreModel.getInitialState();
    }
}
