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
package de.learnlib.benchmarking;

import java.util.Arrays;
import java.util.Collections;
import java.util.function.Consumer;

import de.learnlib.factory.EQOFactory;
import de.learnlib.factory.EQOFactory.EQOCreator;
import de.learnlib.factory.LearnerFactory;
import de.learnlib.factory.option.EQOParams;
import de.learnlib.factory.option.EQOracle;
import de.learnlib.factory.option.Learner;
import de.learnlib.oracle.MembershipOracle;
import net.automatalib.automaton.fsa.DFA;
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.automaton.procedural.SBA;
import net.automatalib.automaton.procedural.SPA;
import net.automatalib.automaton.procedural.SPMM;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.word.Word;
import org.testng.annotations.DataProvider;

public final class Util {

    private static final EQOParams DUMMY_PARAMS = new EQOParams();

    private Util() {
        // prevent instantiation
    }

    @DataProvider(name = "validDFALearners")
    public static Object[] validDFALearners() {
        return Arrays.stream(Learner.values()).filter(Util::isValidDFALearner).toArray();
    }

    @DataProvider(name = "validNFALearners")
    public static Object[] validNFALearners() {
        return Arrays.stream(Learner.values()).filter(Util::isValidNFALearner).toArray();
    }

    @DataProvider(name = "validMealyLearners")
    public static Object[] validMealyLearners() {
        return Arrays.stream(Learner.values()).filter(Util::isValidMealyLearner).toArray();
    }

    @DataProvider(name = "validSBALearners")
    public static Object[] validSBALearners() {
        return Arrays.stream(Learner.values()).filter(Util::isValidSBALearner).toArray();
    }

    @DataProvider(name = "validSPALearners")
    public static Object[] validSPALearners() {
        return Arrays.stream(Learner.values()).filter(Util::isValidSPALearner).toArray();
    }

    @DataProvider(name = "validSPMMLearners")
    public static Object[] validSPMMLearners() {
        return Arrays.stream(Learner.values()).filter(Util::isValidSPMMLearner).toArray();
    }

    @DataProvider(name = "validVPALearners")
    public static Object[] validVPALearners() {
        return Arrays.stream(Learner.values()).filter(Util::isValidVPALearner).toArray();
    }

    public static boolean isValidDFALearner(Learner learner) {
        return isValidLearner(learner, LearnerFactory::getDFALearner);
    }

    public static boolean isValidNFALearner(Learner learner) {
        return isValidLearner(learner, LearnerFactory::getNFALearner);
    }

    public static boolean isValidMealyLearner(Learner learner) {
        return isValidLearner(learner, LearnerFactory::getMealyLearner);
    }

    public static boolean isValidSBALearner(Learner learner) {
        return isValidLearner(learner, LearnerFactory::getSBALearner);
    }

    public static boolean isValidSPALearner(Learner learner) {
        return isValidLearner(learner, LearnerFactory::getSPALearner);
    }

    public static boolean isValidSPMMLearner(Learner learner) {
        return isValidLearner(learner, LearnerFactory::getSPMMLearner);
    }

    public static boolean isValidVPALearner(Learner learner) {
        return isValidLearner(learner, LearnerFactory::getVPALearner);
    }

    private static boolean isValidLearner(Learner learner, Consumer<Learner> factory) {
        // let the factory decide
        try {
            factory.accept(learner);
        } catch (IllegalArgumentException e) {
            return false;
        }
        return true;
    }

    public static boolean isValidDFAOracle(EQOracle oracle) {
        final EQOCreator<DFA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> factory =
                EQOFactory::getRegularAcceptorOracles;
        return isValidOracle(oracle, factory);
    }

    public static boolean isValidNFAOracle(EQOracle oracle) {
        final EQOCreator<NFA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> factory =
                EQOFactory::getNFAOracles;
        return isValidOracle(oracle, factory);
    }

    public static boolean isValidMealyOracle(EQOracle oracle) {
        final EQOCreator<MealyMachine<?, String, ?, String>, String, Word<String>, MembershipOracle<String, Word<String>>>
                factory = EQOFactory::getRegularOutputOracles;
        return isValidOracle(oracle, factory);
    }

    public static boolean isValidSBAOracle(EQOracle oracle) {
        final EQOCreator<SBA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> factory =
                EQOFactory::getSBAOracles;
        return isValidOracle(oracle, factory);
    }

    public static boolean isValidSPAOracle(EQOracle oracle) {
        final EQOCreator<SPA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> factory =
                EQOFactory::getSPAOracles;
        return isValidOracle(oracle, factory);
    }

    public static boolean isValidSPMMOracle(EQOracle oracle) {
        final EQOCreator<SPMM<?, String, ?, String>, String, Word<String>, MembershipOracle<String, Word<String>>>
                factory = EQOFactory::getSPMMOracles;
        return isValidOracle(oracle, factory);
    }

    public static boolean isValidVPAOracle(EQOracle oracle) {
        final EQOCreator<OneSEVPA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> factory =
                EQOFactory::getVPAOracles;
        return isValidOracle(oracle, factory);
    }

    private static boolean isValidOracle(EQOracle oracle, EQOCreator<?, ?, ?, ?> factory) {
        // let the factory decide
        try {
            factory.create(Collections.singletonList(oracle), DUMMY_PARAMS, null, null);
        } catch (IllegalArgumentException e) {
            return false;
        }
        return true;
    }
}
