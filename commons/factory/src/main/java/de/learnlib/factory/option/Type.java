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
package de.learnlib.factory.option;

import net.automatalib.automaton.fsa.DFA;
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.automaton.procedural.SBA;
import net.automatalib.automaton.procedural.SPA;
import net.automatalib.automaton.procedural.SPMM;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.automaton.vpa.OneSEVPA;

/**
 * Supported model types.
 */
public enum Type {
    /**
     * The type for {@link DFA}s.
     */
    DFA,
    /**
     * The type for {@link MealyMachine}s.
     */
    MEALY,
    /**
     * The type for {@link NFA}s.
     */
    NFA,
    /**
     * The type for {@link SBA}s.
     */
    SBA,
    /**
     * The type for {@link SPA}s.
     */
    SPA,
    /**
     * The type for{@link SPMM}s.
     */
    SPMM,
    /**
     * The type for {@link OneSEVPA}s.
     */
    VPA
}
