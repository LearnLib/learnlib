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
package de.learnlib.testsupport;

import java.util.Random;

import de.learnlib.Resumable;
import de.learnlib.algorithm.LearningAlgorithm;
import de.learnlib.oracle.MembershipOracle;
import de.learnlib.oracle.membership.SimulatorOracle;
import net.automatalib.alphabet.VPAlphabet;
import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.alphabet.impl.DefaultVPAlphabet;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.util.automaton.random.RandomAutomata;
import net.automatalib.util.automaton.vpa.OneSEVPAs;
import net.automatalib.word.Word;

public abstract class AbstractResumableLearnerOneSEVPATest<L extends Resumable<T> & LearningAlgorithm<OneSEVPA<?, Character>, Character, Boolean>, T>
        extends AbstractResumableLearnerTest<L, OneSEVPA<?, Character>, VPAlphabet<Character>, MembershipOracle<Character, Boolean>, Character, Boolean, T> {

    private static final int AUTOMATON_SIZE = 10;
    private static final double DEFAULT_PROBABILITY = 0.5;

    @Override
    protected VPAlphabet<Character> getInitialAlphabet() {
        return new DefaultVPAlphabet<>(Alphabets.characters('1', '6'),
                                       Alphabets.characters('a', 'c'),
                                       Alphabets.characters('x', 'z'));
    }

    @Override
    protected OneSEVPA<?, Character> getTarget(VPAlphabet<Character> alphabet) {
        return RandomAutomata.randomOneSEVPA(new Random(RANDOM_SEED),
                                             AUTOMATON_SIZE,
                                             alphabet,
                                             DEFAULT_PROBABILITY,
                                             DEFAULT_PROBABILITY,
                                             true);
    }

    @Override
    protected MembershipOracle<Character, Boolean> getOracle(OneSEVPA<?, Character> target) {
        return new SimulatorOracle<>(target);
    }

    @Override
    protected Word<Character> findSeparatingWord(OneSEVPA<?, Character> target,
                                                 OneSEVPA<?, Character> hyp,
                                                 VPAlphabet<Character> alphabet) {
        return OneSEVPAs.findSeparatingWord(target, hyp, alphabet);
    }
}
