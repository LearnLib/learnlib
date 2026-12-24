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
package de.learnlib.algorithm.adt.learner;

import java.util.Random;

import de.learnlib.algorithm.adt.automaton.ADTState;
import de.learnlib.driver.simulator.MealySimulatorSUL;
import de.learnlib.oracle.AdaptiveMembershipOracle;
import de.learnlib.oracle.membership.SULAdaptiveOracle;
import de.learnlib.testsupport.AbstractResumableLearnerTest;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.util.automaton.Automata;
import net.automatalib.util.automaton.random.RandomAutomata;
import net.automatalib.word.Word;

public class ADTResumableLearnerTest
        extends AbstractResumableLearnerTest<ADTLearner<Integer, Character>, MealyMachine<?, Integer, ?, Character>, Alphabet<Integer>, AdaptiveMembershipOracle<Integer, Character>, Integer, Word<Character>, ADTLearnerState<ADTState<Integer, Character>, Integer, Character>> {

    @Override
    protected Alphabet<Integer> getInitialAlphabet() {
        return Alphabets.integers(1, 5);
    }

    @Override
    protected MealyMachine<?, Integer, ?, Character> getTarget(Alphabet<Integer> alphabet) {
        return RandomAutomata.randomMealy(new Random(42), 15, alphabet, Alphabets.characters('a', 'f'));
    }

    @Override
    protected Word<Integer> findSeparatingWord(MealyMachine<?, Integer, ?, Character> target,
                                               MealyMachine<?, Integer, ?, Character> hyp,
                                               Alphabet<Integer> alphabet) {
        return Automata.findSeparatingWord(target, hyp, alphabet);
    }

    @Override
    protected AdaptiveMembershipOracle<Integer, Character> getOracle(MealyMachine<?, Integer, ?, Character> target) {
        return new SULAdaptiveOracle<>(new MealySimulatorSUL<>(target));
    }

    @Override
    protected ADTLearner<Integer, Character> getLearner(AdaptiveMembershipOracle<Integer, Character> oracle,
                                                        Alphabet<Integer> alphabet) {
        return new ADTLearnerBuilder<Integer, Character>().withAlphabet(alphabet).withOracle(oracle).create();
    }

    @Override
    protected int getRounds() {
        return 3;
    }
}
