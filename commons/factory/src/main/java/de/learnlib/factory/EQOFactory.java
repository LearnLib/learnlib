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

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import java.util.regex.Pattern;

import de.learnlib.factory.option.EQOParams;
import de.learnlib.factory.option.EQOParams.CLIMethod;
import de.learnlib.factory.option.EQOracle;
import de.learnlib.factory.option.Type;
import de.learnlib.oracle.AdaptiveMembershipOracle;
import de.learnlib.oracle.EquivalenceOracle;
import de.learnlib.oracle.MembershipOracle;
import de.learnlib.oracle.equivalence.CLIEQOracle;
import de.learnlib.oracle.equivalence.EQOracleChain;
import de.learnlib.oracle.equivalence.KWayStateCoverEQOracle;
import de.learnlib.oracle.equivalence.KWayTransitionCoverEQOracle;
import de.learnlib.oracle.equivalence.RandomWMethodEQOracle;
import de.learnlib.oracle.equivalence.RandomWordsEQOracle;
import de.learnlib.oracle.equivalence.RandomWpMethodEQOracle;
import de.learnlib.oracle.equivalence.SampleSetEQOracle;
import de.learnlib.oracle.equivalence.StdInEQOracle;
import de.learnlib.oracle.equivalence.WMethodEQOracle;
import de.learnlib.oracle.equivalence.WpMethodEQOracle;
import de.learnlib.oracle.equivalence.vpa.RandomWellMatchedWordsEQOracle;
import de.learnlib.util.mealy.Adaptive2MembershipWrapper;
import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.automaton.UniversalDeterministicAutomaton.RegularAutomaton;
import net.automatalib.automaton.concept.SuffixOutput;
import net.automatalib.automaton.fsa.DFA;
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.automaton.procedural.SBA;
import net.automatalib.automaton.procedural.SPA;
import net.automatalib.automaton.procedural.SPMM;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.serialization.InputModelSerializer;
import net.automatalib.util.automaton.fsa.NFAs;
import net.automatalib.word.Word;

/**
 * Methods for constricting {@link EquivalenceOracle}s.
 */
public final class EQOFactory {

    private EQOFactory() {
        // prevent instantiation
    }

    static <M extends RegularAutomaton<?, String, ?, ?, ?> & SuffixOutput<String, D>, D, T extends CLIEQOracle.OutputTransformer<String, D> & StdInEQOracle.OutputTransformer<String, D>> EQOracleChain<M, String, D> getRegularOracles(
            Collection<EQOracle> eqos,
            EQOParams eqoParams,
            MembershipOracle<String, D> mqo,
            InputModelSerializer<String, ? super M> serializer,
            Function<EQOParams, T> transformerBuilder) {
        final EQOracleChain<M, String, D> chain = new EQOracleChain<>();

        for (EQOracle e : eqos) {
            EquivalenceOracle<? super M, String, D> eqo = switch (e) {
                case W -> new WMethodEQOracle<>(mqo,
                                                eqoParams.wMethod.lookahead,
                                                eqoParams.wMethod.expectedSize,
                                                eqoParams.batchSize);
                case WP -> new WpMethodEQOracle<>(mqo,
                                                  eqoParams.wpMethod.lookahead,
                                                  eqoParams.wpMethod.expectedSize,
                                                  eqoParams.batchSize);
                case RANDOM -> new RandomWordsEQOracle<>(mqo,
                                                         eqoParams.random.minLength,
                                                         eqoParams.random.maxLength,
                                                         eqoParams.random.maxTests,
                                                         new Random(eqoParams.random.seed),
                                                         eqoParams.batchSize);
                case RANDOM_W -> new RandomWMethodEQOracle<>(mqo,
                                                             eqoParams.randomWMethod.minimalSize,
                                                             eqoParams.randomWMethod.rndLength,
                                                             eqoParams.randomWMethod.bound,
                                                             new Random(eqoParams.randomWMethod.seed),
                                                             eqoParams.batchSize);
                case RANDOM_WP -> new RandomWpMethodEQOracle<>(mqo,
                                                               eqoParams.randomWpMethod.minimalSize,
                                                               eqoParams.randomWpMethod.rndLength,
                                                               eqoParams.randomWpMethod.bound,
                                                               new Random(eqoParams.randomWpMethod.seed),
                                                               eqoParams.batchSize);
                case KWAY_S -> new KWayStateCoverEQOracle<>(mqo,
                                                            new Random(eqoParams.kWayState.seed),
                                                            eqoParams.kWayState.randomWalkLen,
                                                            eqoParams.kWayState.k,
                                                            eqoParams.kWayState.combinationMethod,
                                                            eqoParams.batchSize);
                case KWAY_T -> new KWayTransitionCoverEQOracle<>(mqo,
                                                                 new Random(eqoParams.kWayTransition.seed),
                                                                 eqoParams.kWayTransition.randomWalkLen,
                                                                 eqoParams.kWayTransition.numGeneratePaths,
                                                                 eqoParams.kWayTransition.maxPathLen,
                                                                 eqoParams.kWayTransition.maxNumberOfSteps,
                                                                 eqoParams.kWayTransition.k,
                                                                 eqoParams.kWayTransition.optimizationMetric,
                                                                 eqoParams.kWayTransition.generationMethod,
                                                                 eqoParams.batchSize);
                case SAMPLE -> buildSampleSetOracle(eqoParams, mqo);
                case CLI -> buildCLIOracle(eqoParams, serializer, transformerBuilder);
            };
            chain.addOracle(eqo);
        }

        return chain;
    }

    /**
     * Constructs an equivalence oracle (chain) for {@link RegularAutomaton regular automata} that output
     * {@link Boolean}s.
     *
     * @param eqos
     *         the list of oracles to include
     * @param eqoParams
     *         the parameters to use by the constructed oracles
     * @param mqo
     *         the membership oracle to evaluate test queries on
     * @param serializer
     *         the serializer to use for writing the current hypothesis (only needed for {@link EQOracle#CLI})
     * @param <M>
     *         model type
     *
     * @return the equivalence oracle (chain)
     */
    public static <M extends RegularAutomaton<?, String, ?, ?, ?> & SuffixOutput<String, Boolean>> EQOracleChain<M, String, Boolean> getRegularAcceptorOracles(
            Collection<EQOracle> eqos,
            EQOParams eqoParams,
            MembershipOracle<String, Boolean> mqo,
            InputModelSerializer<String, M> serializer) {
        return getRegularOracles(eqos, eqoParams, mqo, serializer, AcceptorOutputTransformer::new);
    }

    /**
     * Constructs an equivalence oracle (chain) for {@link RegularAutomaton regular automata} that output
     * {@link Word}s.
     *
     * @param eqos
     *         the list of oracles to include
     * @param eqoParams
     *         the parameters to use by the constructed oracles
     * @param mqo
     *         the membership oracle to evaluate test queries on
     * @param serializer
     *         the serializer to use for writing the current hypothesis (only needed for {@link EQOracle#CLI})
     * @param <M>
     *         model type
     *
     * @return the equivalence oracle (chain)
     */
    public static <M extends RegularAutomaton<?, String, ?, ?, ?> & SuffixOutput<String, Word<String>>> EQOracleChain<M, String, Word<String>> getRegularOutputOracles(
            Collection<EQOracle> eqos,
            EQOParams eqoParams,
            MembershipOracle<String, Word<String>> mqo,
            InputModelSerializer<String, M> serializer) {
        return getRegularOracles(eqos, eqoParams, mqo, serializer, WordOutputTransformer::new);
    }

    /**
     * Constructs an equivalence oracle (chain) for {@link RegularAutomaton regular automata} that output
     * {@link Word}s.
     *
     * @param eqos
     *         the list of oracles to include
     * @param eqoParams
     *         the parameters to use by the constructed oracles
     * @param mqo
     *         the membership oracle to evaluate test queries on
     * @param serializer
     *         the serializer to use for writing the current hypothesis (only needed for {@link EQOracle#CLI})
     * @param <M>
     *         model type
     *
     * @return the equivalence oracle (chain)
     */
    public static <M extends RegularAutomaton<?, String, ?, ?, ?> & SuffixOutput<String, Word<String>>> EQOracleChain<M, String, Word<String>> getAdaptiveOracles(
            Collection<EQOracle> eqos,
            EQOParams eqoParams,
            AdaptiveMembershipOracle<String, String> mqo,
            InputModelSerializer<String, M> serializer) {
        return getRegularOracles(eqos,
                                 eqoParams,
                                 new Adaptive2MembershipWrapper<>(mqo),
                                 serializer,
                                 WordOutputTransformer::new);
    }

    /**
     * Constructs an equivalence oracle (chain) for {@link NFA}s.
     *
     * @param eqos
     *         the list of oracles to include
     * @param eqoParams
     *         the parameters to use by the constructed oracles
     * @param mqo
     *         the membership oracle to evaluate test queries on
     * @param serializer
     *         the serializer to use for writing the current hypothesis (only needed for {@link EQOracle#CLI})
     *
     * @return the equivalence oracle (chain)
     */
    public static EQOracleChain<NFA<?, String>, String, Boolean> getNFAOracles(Collection<EQOracle> eqos,
                                                                               EQOParams eqoParams,
                                                                               MembershipOracle<String, Boolean> mqo,
                                                                               InputModelSerializer<String, ? super NFA<?, String>> serializer) {
        final EQOracleChain<? super DFA<?, String>, String, Boolean> chain =
                getRegularOracles(eqos, eqoParams, mqo, serializer, AcceptorOutputTransformer::new);
        final EQOracleChain<NFA<?, String>, String, Boolean> result = new EQOracleChain<>();

        for (EquivalenceOracle<? super DFA<?, String>, String, Boolean> eqo : chain.getOracles()) {
            result.addOracle((hyp, inputs) -> eqo.findCounterExample(NFAs.determinize(hyp,
                                                                                      Alphabets.fromCollection(inputs)),
                                                                     inputs));
        }

        return result;
    }

    /**
     * Constructs an equivalence oracle (chain) for {@link SBA}s.
     *
     * @param eqos
     *         the list of oracles to include
     * @param eqoParams
     *         the parameters to use by the constructed oracles
     * @param mqo
     *         the membership oracle to evaluate test queries on
     * @param serializer
     *         the serializer to use for writing the current hypothesis (only needed for {@link EQOracle#CLI})
     *
     * @return the equivalence oracle (chain)
     */
    public static EQOracleChain<SBA<?, String>, String, Boolean> getSBAOracles(Collection<EQOracle> eqos,
                                                                               EQOParams eqoParams,
                                                                               MembershipOracle<String, Boolean> mqo,
                                                                               InputModelSerializer<String, SBA<?, String>> serializer) {
        final EQOracleChain<SBA<?, String>, String, Boolean> chain = new EQOracleChain<>();

        for (EQOracle e : eqos) {
            EquivalenceOracle<? super SBA<?, String>, String, Boolean> eqo = switch (e) {
                case W -> new de.learnlib.oracle.equivalence.sba.WMethodEQOracle<>(mqo,
                                                                                   eqoParams.wMethod.lookahead,
                                                                                   eqoParams.wMethod.expectedSize,
                                                                                   eqoParams.batchSize);
                case RANDOM -> buildRandomWellMatchedOracle(eqoParams, mqo);
                case SAMPLE -> buildSampleSetOracle(eqoParams, mqo);
                case CLI -> buildCLIOracle(eqoParams, serializer, AcceptorOutputTransformer::new);
                default -> throw new UnsupportedCombinationException(buildErrorMsg(Type.SBA, e));
            };
            chain.addOracle(eqo);
        }

        return chain;
    }

    /**
     * Constructs an equivalence oracle (chain) for {@link SPA}s.
     *
     * @param eqos
     *         the list of oracles to include
     * @param eqoParams
     *         the parameters to use by the constructed oracles
     * @param mqo
     *         the membership oracle to evaluate test queries on
     * @param serializer
     *         the serializer to use for writing the current hypothesis (only needed for {@link EQOracle#CLI})
     *
     * @return the equivalence oracle (chain)
     */
    public static EQOracleChain<SPA<?, String>, String, Boolean> getSPAOracles(Collection<EQOracle> eqos,
                                                                               EQOParams eqoParams,
                                                                               MembershipOracle<String, Boolean> mqo,
                                                                               InputModelSerializer<String, SPA<?, String>> serializer) {
        final EQOracleChain<SPA<?, String>, String, Boolean> chain = new EQOracleChain<>();

        for (EQOracle e : eqos) {
            EquivalenceOracle<? super SPA<?, String>, String, Boolean> eqo = switch (e) {
                case W -> new de.learnlib.oracle.equivalence.spa.WMethodEQOracle<>(mqo,
                                                                                   eqoParams.wMethod.lookahead,
                                                                                   eqoParams.wMethod.expectedSize,
                                                                                   eqoParams.batchSize);
                case WP -> new de.learnlib.oracle.equivalence.spa.WpMethodEQOracle<>(mqo,
                                                                                     eqoParams.wpMethod.lookahead,
                                                                                     eqoParams.wpMethod.expectedSize,
                                                                                     eqoParams.batchSize);
                case RANDOM -> buildRandomWellMatchedOracle(eqoParams, mqo);
                case SAMPLE -> buildSampleSetOracle(eqoParams, mqo);
                case CLI -> buildCLIOracle(eqoParams, serializer, AcceptorOutputTransformer::new);
                default -> throw new UnsupportedCombinationException(buildErrorMsg(Type.SPA, e));
            };
            chain.addOracle(eqo);
        }

        return chain;
    }

    /**
     * Constructs an equivalence oracle (chain) for {@link SPMM}s.
     *
     * @param eqos
     *         the list of oracles to include
     * @param eqoParams
     *         the parameters to use by the constructed oracles
     * @param mqo
     *         the membership oracle to evaluate test queries on
     * @param serializer
     *         the serializer to use for writing the current hypothesis (only needed for {@link EQOracle#CLI})
     *
     * @return the equivalence oracle (chain)
     */
    public static EQOracleChain<SPMM<?, String, ?, String>, String, Word<String>> getSPMMOracles(Collection<EQOracle> eqos,
                                                                                                 EQOParams eqoParams,
                                                                                                 MembershipOracle<String, Word<String>> mqo,
                                                                                                 InputModelSerializer<String, SPMM<?, String, ?, String>> serializer) {
        final EQOracleChain<SPMM<?, String, ?, String>, String, Word<String>> chain = new EQOracleChain<>();

        for (EQOracle e : eqos) {
            EquivalenceOracle<? super SPMM<?, String, ?, String>, String, Word<String>> eqo = switch (e) {
                case W -> new de.learnlib.oracle.equivalence.spmm.WMethodEQOracle<>(mqo,
                                                                                    eqoParams.wMethod.lookahead,
                                                                                    eqoParams.wMethod.expectedSize,
                                                                                    eqoParams.batchSize);
                case RANDOM -> buildRandomWellMatchedOracle(eqoParams, mqo);
                case SAMPLE -> buildSampleSetOracle(eqoParams, mqo);
                case CLI -> buildCLIOracle(eqoParams, serializer, WordOutputTransformer::new);
                default -> throw new UnsupportedCombinationException(buildErrorMsg(Type.SPMM, e));
            };
            chain.addOracle(eqo);
        }

        return chain;
    }

    /**
     * Constructs an equivalence oracle (chain) for {@link OneSEVPA}s.
     *
     * @param eqos
     *         the list of oracles to include
     * @param eqoParams
     *         the parameters to use by the constructed oracles
     * @param mqo
     *         the membership oracle to evaluate test queries on
     * @param serializer
     *         the serializer to use for writing the current hypothesis (only needed for {@link EQOracle#CLI})
     *
     * @return the equivalence oracle (chain)
     */
    public static EQOracleChain<OneSEVPA<?, String>, String, Boolean> getVPAOracles(Collection<EQOracle> eqos,
                                                                                    EQOParams eqoParams,
                                                                                    MembershipOracle<String, Boolean> mqo,
                                                                                    InputModelSerializer<String, OneSEVPA<?, String>> serializer) {
        final EQOracleChain<OneSEVPA<?, String>, String, Boolean> chain = new EQOracleChain<>();

        for (EQOracle e : eqos) {
            EquivalenceOracle<? super OneSEVPA<?, String>, String, Boolean> eqo = switch (e) {
                case RANDOM -> buildRandomWellMatchedOracle(eqoParams, mqo);
                case SAMPLE -> buildSampleSetOracle(eqoParams, mqo);
                case CLI -> buildCLIOracle(eqoParams, serializer, AcceptorOutputTransformer::new);
                default -> throw new UnsupportedCombinationException(buildErrorMsg(Type.VPA, e));
            };
            chain.addOracle(eqo);
        }

        return chain;
    }

    private static <I, D> RandomWellMatchedWordsEQOracle<I, D> buildRandomWellMatchedOracle(EQOParams eqoParams,
                                                                                            MembershipOracle<I, D> oracle) {
        return new RandomWellMatchedWordsEQOracle<>(new Random(eqoParams.random.seed),
                                                    oracle,
                                                    eqoParams.random.callProb,
                                                    eqoParams.random.maxTests,
                                                    eqoParams.random.minLength,
                                                    eqoParams.random.maxLength,
                                                    eqoParams.batchSize);
    }

    private static <D> SampleSetEQOracle<String, D> buildSampleSetOracle(EQOParams eqoParams,
                                                                         MembershipOracle<String, D> oracle) {
        final List<String> samples = eqoParams.samples.samples;
        final SampleSetEQOracle<String, D> sampleSetOracle = new SampleSetEQOracle<>();

        if (!samples.isEmpty()) {

            final Pattern pattern = Pattern.compile(eqoParams.samples.split);
            final List<Word<String>> tmp = new ArrayList<>(samples.size());

            for (String s : samples) {
                String[] words = pattern.split(s);
                tmp.add(Word.fromArray(words, 0, words.length));
            }

            sampleSetOracle.addAll(oracle, tmp);
        }

        return sampleSetOracle;
    }

    private static <A, D, T extends CLIEQOracle.OutputTransformer<String, D> & StdInEQOracle.OutputTransformer<String, D>> EquivalenceOracle<A, String, D> buildCLIOracle(
            EQOParams eqoParams,
            InputModelSerializer<String, ? super A> serializer,
            Function<EQOParams, T> transformerBuilder) {
        final File path = verifyPath(eqoParams.cliMethod.path);

        if (eqoParams.cliMethod.stdin) {
            return new StdInEQOracle<>(buildCLIEQOCommandLine(eqoParams, path),
                                       serializer,
                                       transformerBuilder.apply(eqoParams));
        } else {
            return new CLIEQOracle<>(buildCLIEQOCommandLine(eqoParams, path),
                                     serializer,
                                     transformerBuilder.apply(eqoParams));
        }
    }

    private static List<String> buildCLIEQOCommandLine(EQOParams eqoParams, File file) {
        final File path = verifyPath(file);
        final String absolutePath = path.getAbsolutePath();
        if (eqoParams.cliMethod.additionalArguments.isEmpty()) {
            return Collections.singletonList(absolutePath);
        } else {
            final List<String> cmd = new ArrayList<>(eqoParams.cliMethod.additionalArguments.size() + 1);
            cmd.add(absolutePath);
            cmd.addAll(eqoParams.cliMethod.additionalArguments);
            return cmd;
        }
    }

    private static File verifyPath(File file) {
        if (file == null || !file.exists()) {
            throw new IllegalArgumentException(String.format("Specified EQO '%s' does not exist", file));
        }
        return file;
    }

    private static String buildErrorMsg(Type type, EQOracle eqo) {
        return String.format("Type '%s' does not support oracle '%s'", type, eqo);
    }

    private abstract static class AbstractOutputTransformer<D>
            implements CLIEQOracle.OutputTransformer<String, D>, StdInEQOracle.OutputTransformer<String, D> {

        protected final Pattern inputSplitter;
        protected final Pattern outputSplitter;

        private AbstractOutputTransformer(EQOParams eqoParams) {
            final CLIMethod method = eqoParams.cliMethod;
            this.inputSplitter = Pattern.compile(method.inputDelimiter);
            this.outputSplitter = Pattern.compile(method.outputDelimiter);
        }

        @Override
        public Word<String> transformInput(String output) {
            final String in = getInputOrOutput(output, 0);
            return Word.fromSymbols(inputSplitter.split(in));
        }

        protected String getInputOrOutput(String output, int idx) {
            final String[] split = outputSplitter.split(output);

            if (split.length != 2) {
                throw new IllegalArgumentException(String.format(
                        "Format '%s' could not be split into two parts using '%s'.",
                        output,
                        outputSplitter.pattern()));
            }

            return split[idx].trim();
        }
    }

    private static final class AcceptorOutputTransformer extends AbstractOutputTransformer<Boolean> {

        private AcceptorOutputTransformer(EQOParams eqoParams) {
            super(eqoParams);
        }

        @Override
        public Boolean transformOutput(String output) {
            final String out = getInputOrOutput(output, 1);
            return Boolean.parseBoolean(out);
        }
    }

    private static final class WordOutputTransformer extends AbstractOutputTransformer<Word<String>> {

        private WordOutputTransformer(EQOParams eqoParams) {
            super(eqoParams);
        }

        @Override
        public Word<String> transformOutput(String output) {
            final String out = getInputOrOutput(output, 1);
            return Word.fromSymbols(inputSplitter.split(out));
        }
    }

}
