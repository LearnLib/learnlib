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
import de.learnlib.algorithm.adt.learner.ADTLearner;
import de.learnlib.algorithm.lsharp.LSharpMealy;
import de.learnlib.algorithm.nlstar.NLStarLearner;
import de.learnlib.algorithm.observationpack.vpa.OPLearnerVPABuilder;
import de.learnlib.algorithm.procedural.SymbolWrapper;
import de.learnlib.algorithm.procedural.sba.SBALearner;
import de.learnlib.algorithm.procedural.spa.SPALearner;
import de.learnlib.algorithm.procedural.spmm.SPMMLearner;
import de.learnlib.algorithm.ttt.vpa.TTTLearnerVPABuilder;
import de.learnlib.factory.adapter.Constructor.AdaptiveConstructor;
import de.learnlib.factory.adapter.Constructor.DFAConstructor;
import de.learnlib.factory.adapter.Constructor.MealyConstructor;
import de.learnlib.factory.adapter.Constructor.PresetConstructor;
import de.learnlib.factory.adapter.ProceduralDFAAdapter.ExtensibleLStarDFAAdapter;
import de.learnlib.factory.adapter.ProceduralDFAAdapter.KearnsVaziraniDFAAdapter;
import de.learnlib.factory.adapter.ProceduralDFAAdapter.LLambdaDFAAdapter;
import de.learnlib.factory.adapter.ProceduralDFAAdapter.MalerPnueliDFAAdapter;
import de.learnlib.factory.adapter.ProceduralDFAAdapter.OPLearnerDFAAdapter;
import de.learnlib.factory.adapter.ProceduralDFAAdapter.RivestSchapireDFAAdapter;
import de.learnlib.factory.adapter.ProceduralDFAAdapter.TTTLambdaDFAAdapter;
import de.learnlib.factory.adapter.ProceduralDFAAdapter.TTTLearnerDFAAdapter;
import de.learnlib.factory.adapter.ProceduralMealyAdapter.ExtensibleLStarMealyAdapter;
import de.learnlib.factory.adapter.ProceduralMealyAdapter.KearnsVaziraniMealyAdapter;
import de.learnlib.factory.adapter.ProceduralMealyAdapter.LLambdaMealyAdapter;
import de.learnlib.factory.adapter.ProceduralMealyAdapter.MalerPnueliMealyAdapter;
import de.learnlib.factory.adapter.ProceduralMealyAdapter.MealyDHCAdapter;
import de.learnlib.factory.adapter.ProceduralMealyAdapter.OPLearnerMealyAdapter;
import de.learnlib.factory.adapter.ProceduralMealyAdapter.RivestSchapireMealyAdapter;
import de.learnlib.factory.adapter.ProceduralMealyAdapter.SparseLearnerAdapter;
import de.learnlib.factory.adapter.ProceduralMealyAdapter.TTTLambdaMealyAdapter;
import de.learnlib.factory.adapter.ProceduralMealyAdapter.TTTLearnerMealyAdapter;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.alphabet.ProceduralInputAlphabet;
import net.automatalib.alphabet.VPAlphabet;
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.automaton.procedural.SBA;
import net.automatalib.automaton.procedural.SPA;
import net.automatalib.automaton.procedural.SPMM;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.word.Word;

/**
 * Methods for constructing {@link LearningAlgorithm}s. {@link UnsupportedCombinationException}s may be thrown in case
 * learners for unsupported {@link Type}s are requested.
 */
public final class LearnerFactory {

    private LearnerFactory() {
        // prevent instantiation
    }

    public static <I> DFAConstructor<Alphabet<I>, I> getDFALearner(Learner learner) {
        return switch (learner) {
            case KEARNS_VAZIRANI -> KearnsVaziraniDFAAdapter::new;
            case L_LAMBDA -> LLambdaDFAAdapter::new;
            case L_STAR -> ExtensibleLStarDFAAdapter::new;
            case MALER_PNUELI -> MalerPnueliDFAAdapter::new;
            case OBSERVATION_PACK -> OPLearnerDFAAdapter::new;
            case RIVEST_SCHAPIRE -> RivestSchapireDFAAdapter::new;
            case TTT -> TTTLearnerDFAAdapter::new;
            case TTT_LAMBDA -> TTTLambdaDFAAdapter::new;
            default -> throw new UnsupportedCombinationException(buildErrorMsg(learner, Type.DFA));
        };
    }

    public static <I, O> MealyConstructor<Alphabet<I>, I, O> getMealyLearner(Learner learner) {
        return switch (learner) {
            case DHC -> MealyDHCAdapter::new;
            case KEARNS_VAZIRANI -> KearnsVaziraniMealyAdapter::new;
            case L_LAMBDA -> LLambdaMealyAdapter::new;
            case L_STAR -> ExtensibleLStarMealyAdapter::new;
            case MALER_PNUELI -> MalerPnueliMealyAdapter::new;
            case OBSERVATION_PACK -> OPLearnerMealyAdapter::new;
            case RIVEST_SCHAPIRE -> RivestSchapireMealyAdapter::new;
            case SPARSE -> SparseLearnerAdapter::new;
            case TTT -> TTTLearnerMealyAdapter::new;
            case TTT_LAMBDA -> TTTLambdaMealyAdapter::new;
            default -> throw new UnsupportedCombinationException(buildErrorMsg(learner, Type.MEALY));
        };
    }

    public static <I, O> AdaptiveConstructor<Alphabet<I>, MealyMachine<?, I, ?, O>, I, O> getAdaptiveLearner(Learner learner) {
        return switch (learner) {
            case ADT -> ADTLearner::new;
            case L_SHARP -> LSharpMealy::new;
            default -> throw new UnsupportedCombinationException(buildErrorMsg(learner, Type.MEALY));
        };
    }

    public static <I> PresetConstructor<Alphabet<I>, NFA<?, I>, I, Boolean> getNFALearner(Learner learner) {
        if (learner == Learner.NL_STAR) {
            return NLStarLearner::new;
        }
        throw new UnsupportedCombinationException(buildErrorMsg(learner, Type.NFA));
    }

    public static <I> PresetConstructor<ProceduralInputAlphabet<I>, SBA<?, I>, I, Boolean> getSBALearner(Learner learner) {
        final DFAConstructor<Alphabet<SymbolWrapper<I>>, SymbolWrapper<I>> inner = getDFALearner(learner);
        return (alph, mqo) -> new SBALearner<>(alph, mqo, inner::constructLearner);
    }

    public static <I> PresetConstructor<ProceduralInputAlphabet<I>, SPA<?, I>, I, Boolean> getSPALearner(Learner learner) {
        final DFAConstructor<Alphabet<I>, I> inner = getDFALearner(learner);
        return (alph, mqo) -> new SPALearner<>(alph, mqo, inner::constructLearner);
    }

    public static <I> PresetConstructor<ProceduralInputAlphabet<I>, SPMM<?, I, ?, String>, I, Word<String>> getSPMMLearner(
            Learner learner) {
        final MealyConstructor<Alphabet<SymbolWrapper<I>>, SymbolWrapper<I>, String> inner = getMealyLearner(learner);
        return (alph, mqo) -> new SPMMLearner<>(alph, "error", mqo, inner::constructLearner);
    }

    public static <I> PresetConstructor<VPAlphabet<I>, OneSEVPA<?, I>, I, Boolean> getVPALearner(Learner learner) {
        return switch (learner) {
            case OBSERVATION_PACK ->
                    (alphabet, mqo) -> new OPLearnerVPABuilder<I>().withAlphabet(alphabet).withOracle(mqo).create();
            case TTT ->
                    (alphabet, mqo) -> new TTTLearnerVPABuilder<I>().withAlphabet(alphabet).withOracle(mqo).create();
            default -> throw new UnsupportedCombinationException(buildErrorMsg(learner, Type.VPA));
        };
    }

    private static String buildErrorMsg(Learner learner, Type type) {
        return String.format("Learner '%s' does not support type '%s'", learner, type);
    }
}
