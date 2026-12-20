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
package de.learnlib.factory;

import de.learnlib.algorithm.LearningAlgorithm;
import de.learnlib.algorithm.LearningAlgorithm.DFALearner;
import de.learnlib.algorithm.LearningAlgorithm.MealyLearner;
import de.learnlib.algorithm.adt.learner.ADTLearner;
import de.learnlib.algorithm.dhc.mealy.MealyDHC;
import de.learnlib.algorithm.kv.dfa.KearnsVaziraniDFA;
import de.learnlib.algorithm.kv.mealy.KearnsVaziraniMealy;
import de.learnlib.algorithm.lambda.lstar.LLambdaDFA;
import de.learnlib.algorithm.lambda.lstar.LLambdaMealy;
import de.learnlib.algorithm.lambda.ttt.dfa.TTTLambdaDFA;
import de.learnlib.algorithm.lambda.ttt.mealy.TTTLambdaMealy;
import de.learnlib.algorithm.lsharp.LSharpMealy;
import de.learnlib.algorithm.lstar.dfa.ExtensibleLStarDFA;
import de.learnlib.algorithm.lstar.mealy.ExtensibleLStarMealy;
import de.learnlib.algorithm.malerpnueli.MalerPnueliDFA;
import de.learnlib.algorithm.malerpnueli.MalerPnueliMealy;
import de.learnlib.algorithm.nlstar.NLStarLearner;
import de.learnlib.algorithm.observationpack.dfa.OPLearnerDFA;
import de.learnlib.algorithm.observationpack.mealy.OPLearnerMealy;
import de.learnlib.algorithm.observationpack.vpa.OPLearnerVPA;
import de.learnlib.algorithm.procedural.sba.SBALearner;
import de.learnlib.algorithm.procedural.spa.SPALearner;
import de.learnlib.algorithm.procedural.spmm.SPMMLearner;
import de.learnlib.algorithm.rivestschapire.RivestSchapireDFA;
import de.learnlib.algorithm.rivestschapire.RivestSchapireMealy;
import de.learnlib.algorithm.sparse.SparseLearner;
import de.learnlib.algorithm.ttt.dfa.TTTLearnerDFA;
import de.learnlib.algorithm.ttt.mealy.TTTLearnerMealy;
import de.learnlib.algorithm.ttt.vpa.TTTLearnerVPA;
import de.learnlib.factory.adapter.Constructor.AdaptiveConstructor;
import de.learnlib.factory.adapter.Constructor.DFAConstructor;
import de.learnlib.factory.adapter.Constructor.MealyConstructor;
import de.learnlib.factory.adapter.Constructor.PresetConstructor;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.util.AcceptorNullOracle;
import de.learnlib.factory.util.AdaptiveNullOracle;
import de.learnlib.factory.util.TransducerNullOracle;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.alphabet.ProceduralInputAlphabet;
import net.automatalib.alphabet.VPAlphabet;
import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.alphabet.impl.DefaultProceduralInputAlphabet;
import net.automatalib.alphabet.impl.DefaultVPAlphabet;
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.automaton.procedural.SBA;
import net.automatalib.automaton.procedural.SPA;
import net.automatalib.automaton.procedural.SPMM;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.word.Word;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LearnerFactoryTest {

    @DataProvider(name = "dfa")
    private static Object[][] dfaConfigs() {
        final Object[][] result = new Object[Learner.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Learner value : Learner.values()) {
            result[value.ordinal()] = switch (value) {
                case ADT, DHC, L_SHARP, NL_STAR, SPARSE -> new Object[] {value, Exception.class};
                case KEARNS_VAZIRANI -> new Object[] {value, KearnsVaziraniDFA.class};
                case L_LAMBDA -> new Object[] {value, LLambdaDFA.class};
                case L_STAR -> new Object[] {value, ExtensibleLStarDFA.class};
                case MALER_PNUELI -> new Object[] {value, MalerPnueliDFA.class};
                case OBSERVATION_PACK -> new Object[] {value, OPLearnerDFA.class};
                case RIVEST_SCHAPIRE -> new Object[] {value, RivestSchapireDFA.class};
                case TTT -> new Object[] {value, TTTLearnerDFA.class};
                case TTT_LAMBDA -> new Object[] {value, TTTLambdaDFA.class};
            };
        }

        return result;
    }

    @Test(dataProvider = "dfa")
    public void testDFALearners(Learner learner, Class<?> clazz) {
        if (Exception.class.isAssignableFrom(clazz)) {
            Assert.assertThrows(UnsupportedCombinationException.class, () -> LearnerFactory.getDFALearner(learner));
        } else {
            final DFAConstructor<Alphabet<String>, String> dfaConstructor = LearnerFactory.getDFALearner(learner);
            final DFALearner<String> instance =
                    dfaConstructor.constructLearner(Alphabets.fromArray(), new AcceptorNullOracle());
            Assert.assertTrue(clazz.isInstance(instance));
        }
    }

    @DataProvider(name = "mealy")
    private static Object[][] mealyConfigs() {
        final Object[][] result = new Object[Learner.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Learner value : Learner.values()) {
            result[value.ordinal()] = switch (value) {
                case ADT, L_SHARP, NL_STAR -> new Object[] {value, Exception.class};
                case DHC -> new Object[] {value, MealyDHC.class};
                case KEARNS_VAZIRANI -> new Object[] {value, KearnsVaziraniMealy.class};
                case L_LAMBDA -> new Object[] {value, LLambdaMealy.class};
                case L_STAR -> new Object[] {value, ExtensibleLStarMealy.class};
                case MALER_PNUELI -> new Object[] {value, MalerPnueliMealy.class};
                case OBSERVATION_PACK -> new Object[] {value, OPLearnerMealy.class};
                case RIVEST_SCHAPIRE -> new Object[] {value, RivestSchapireMealy.class};
                case SPARSE -> new Object[] {value, SparseLearner.class};
                case TTT -> new Object[] {value, TTTLearnerMealy.class};
                case TTT_LAMBDA -> new Object[] {value, TTTLambdaMealy.class};
            };
        }

        return result;
    }

    @Test(dataProvider = "mealy")
    public void testMealyLearners(Learner learner, Class<?> clazz) {
        if (Exception.class.isAssignableFrom(clazz)) {
            Assert.assertThrows(UnsupportedCombinationException.class, () -> LearnerFactory.getMealyLearner(learner));
        } else {
            final MealyConstructor<Alphabet<String>, String, String> mealyConstructor =
                    LearnerFactory.getMealyLearner(learner);
            final MealyLearner<String, String> instance =
                    mealyConstructor.constructLearner(Alphabets.fromArray(), new TransducerNullOracle());
            Assert.assertTrue(clazz.isInstance(instance));
        }
    }

    @DataProvider(name = "adaptive")
    private static Object[][] adaptiveConfigs() {
        final Object[][] result = new Object[Learner.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Learner value : Learner.values()) {
            result[value.ordinal()] = switch (value) {
                case ADT -> new Object[] {value, ADTLearner.class};
                case DHC, KEARNS_VAZIRANI, L_LAMBDA, L_STAR, MALER_PNUELI, NL_STAR, OBSERVATION_PACK, RIVEST_SCHAPIRE,
                     SPARSE, TTT, TTT_LAMBDA -> new Object[] {value, Exception.class};
                case L_SHARP -> new Object[] {value, LSharpMealy.class};
            };
        }

        return result;
    }

    @Test(dataProvider = "adaptive")
    public void testAdaptiveLearners(Learner learner, Class<?> clazz) {
        if (Exception.class.isAssignableFrom(clazz)) {
            Assert.assertThrows(UnsupportedCombinationException.class,
                                () -> LearnerFactory.getAdaptiveLearner(learner));
        } else {
            final AdaptiveConstructor<Alphabet<String>, MealyMachine<?, String, ?, String>, String, String>
                    adaptiveConstructor = LearnerFactory.getAdaptiveLearner(learner);
            final LearningAlgorithm<MealyMachine<?, String, ?, String>, String, Word<String>> instance =
                    adaptiveConstructor.constructLearner(Alphabets.fromArray(), new AdaptiveNullOracle());
            Assert.assertTrue(clazz.isInstance(instance));
        }
    }

    @DataProvider(name = "nfa")
    private static Object[][] nfaConfigs() {
        final Object[][] result = new Object[Learner.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Learner value : Learner.values()) {
            result[value.ordinal()] = switch (value) {
                case ADT, DHC, KEARNS_VAZIRANI, L_LAMBDA, L_SHARP, L_STAR, MALER_PNUELI, OBSERVATION_PACK,
                     RIVEST_SCHAPIRE, SPARSE, TTT, TTT_LAMBDA -> new Object[] {value, Exception.class};
                case NL_STAR -> new Object[] {value, NLStarLearner.class};
            };
        }

        return result;
    }

    @Test(dataProvider = "nfa")
    public void testNFALearners(Learner learner, Class<?> clazz) {
        if (Exception.class.isAssignableFrom(clazz)) {
            Assert.assertThrows(UnsupportedCombinationException.class, () -> LearnerFactory.getNFALearner(learner));
        } else {
            final PresetConstructor<Alphabet<String>, NFA<?, String>, String, Boolean> nfaConstructor =
                    LearnerFactory.getNFALearner(learner);
            final LearningAlgorithm<NFA<?, String>, String, Boolean> instance =
                    nfaConstructor.constructLearner(Alphabets.fromArray(), new AcceptorNullOracle());
            Assert.assertTrue(clazz.isInstance(instance));
        }
    }

    @DataProvider(name = "sba")
    private static Object[][] sbaConfigs() {
        final Object[][] result = new Object[Learner.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Learner value : Learner.values()) {
            result[value.ordinal()] = switch (value) {
                case ADT, DHC, L_SHARP, NL_STAR, SPARSE -> new Object[] {value, Exception.class};
                case KEARNS_VAZIRANI, L_LAMBDA, L_STAR, MALER_PNUELI, OBSERVATION_PACK, RIVEST_SCHAPIRE, TTT,
                     TTT_LAMBDA -> new Object[] {value, SBALearner.class};
            };
        }

        return result;
    }

    @Test(dataProvider = "sba")
    public void testSBALearners(Learner learner, Class<?> clazz) {
        if (Exception.class.isAssignableFrom(clazz)) {
            Assert.assertThrows(UnsupportedCombinationException.class, () -> LearnerFactory.getSBALearner(learner));
        } else {
            final PresetConstructor<ProceduralInputAlphabet<String>, SBA<?, String>, String, Boolean> sbaConstructor =
                    LearnerFactory.getSBALearner(learner);
            final LearningAlgorithm<SBA<?, String>, String, Boolean> instance =
                    sbaConstructor.constructLearner(new DefaultProceduralInputAlphabet<>(Alphabets.fromArray(),
                                                                                         Alphabets.fromArray(),
                                                                                         ""), new AcceptorNullOracle());
            Assert.assertTrue(clazz.isInstance(instance));
        }
    }

    @DataProvider(name = "spa")
    private static Object[][] spaConfigs() {
        final Object[][] result = new Object[Learner.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Learner value : Learner.values()) {
            result[value.ordinal()] = switch (value) {
                case ADT, DHC, L_SHARP, NL_STAR, SPARSE -> new Object[] {value, Exception.class};
                case KEARNS_VAZIRANI, L_LAMBDA, L_STAR, MALER_PNUELI, OBSERVATION_PACK, RIVEST_SCHAPIRE, TTT,
                     TTT_LAMBDA -> new Object[] {value, SPALearner.class};
            };
        }

        return result;
    }

    @Test(dataProvider = "spa")
    public void testSPALearners(Learner learner, Class<?> clazz) {
        if (Exception.class.isAssignableFrom(clazz)) {
            Assert.assertThrows(UnsupportedCombinationException.class, () -> LearnerFactory.getSBALearner(learner));
        } else {
            final PresetConstructor<ProceduralInputAlphabet<String>, SPA<?, String>, String, Boolean> spaConstructor =
                    LearnerFactory.getSPALearner(learner);
            final LearningAlgorithm<SPA<?, String>, String, Boolean> instance =
                    spaConstructor.constructLearner(new DefaultProceduralInputAlphabet<>(Alphabets.fromArray(),
                                                                                         Alphabets.fromArray(),
                                                                                         ""), new AcceptorNullOracle());
            Assert.assertTrue(clazz.isInstance(instance));
        }
    }

    @DataProvider(name = "spmm")
    private static Object[][] spmmConfigs() {
        final Object[][] result = new Object[Learner.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Learner value : Learner.values()) {
            result[value.ordinal()] = switch (value) {
                case ADT, L_SHARP, NL_STAR -> new Object[] {value, Exception.class};
                case DHC, KEARNS_VAZIRANI, L_LAMBDA, L_STAR, MALER_PNUELI, OBSERVATION_PACK, RIVEST_SCHAPIRE, SPARSE,
                     TTT, TTT_LAMBDA -> new Object[] {value, SPMMLearner.class};
            };
        }

        return result;
    }

    @Test(dataProvider = "spmm")
    public void testSPMMLearners(Learner learner, Class<?> clazz) {
        if (Exception.class.isAssignableFrom(clazz)) {
            Assert.assertThrows(UnsupportedCombinationException.class, () -> LearnerFactory.getSBALearner(learner));
        } else {
            final PresetConstructor<ProceduralInputAlphabet<String>, SPMM<?, String, ?, String>, String, Word<String>>
                    spmmConstructor = LearnerFactory.getSPMMLearner(learner);
            final LearningAlgorithm<SPMM<?, String, ?, String>, String, Word<String>> instance =
                    spmmConstructor.constructLearner(new DefaultProceduralInputAlphabet<>(Alphabets.fromArray(),
                                                                                          Alphabets.fromArray(),
                                                                                          ""),
                                                     new TransducerNullOracle());
            Assert.assertTrue(clazz.isInstance(instance));
        }
    }

    @DataProvider(name = "vpa")
    private static Object[][] vpaConfigs() {
        final Object[][] result = new Object[Learner.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Learner value : Learner.values()) {
            result[value.ordinal()] = switch (value) {
                case ADT, DHC, KEARNS_VAZIRANI, L_LAMBDA, L_SHARP, L_STAR, MALER_PNUELI, NL_STAR, RIVEST_SCHAPIRE,
                     SPARSE, TTT_LAMBDA -> new Object[] {value, Exception.class};
                case OBSERVATION_PACK -> new Object[] {value, OPLearnerVPA.class};
                case TTT -> new Object[] {value, TTTLearnerVPA.class};
            };
        }

        return result;
    }

    @Test(dataProvider = "vpa")
    public void testVPALearners(Learner learner, Class<?> clazz) {
        if (Exception.class.isAssignableFrom(clazz)) {
            Assert.assertThrows(UnsupportedCombinationException.class, () -> LearnerFactory.getVPALearner(learner));
        } else {
            final PresetConstructor<VPAlphabet<String>, OneSEVPA<?, String>, String, Boolean> vpaConstructor =
                    LearnerFactory.getVPALearner(learner);
            final LearningAlgorithm<OneSEVPA<?, String>, String, Boolean> instance =
                    vpaConstructor.constructLearner(new DefaultVPAlphabet<>(Alphabets.fromArray(),
                                                                            Alphabets.fromArray(),
                                                                            Alphabets.fromArray()),
                                                    new AcceptorNullOracle());
            Assert.assertTrue(clazz.isInstance(instance));
        }
    }
}
