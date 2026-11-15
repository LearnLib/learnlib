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
package de.learnlib.cli.factory;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import java.util.regex.Pattern;

import de.learnlib.cli.option.EQOParams.CLIMethod;
import de.learnlib.cli.option.EQOracle;
import de.learnlib.cli.option.Options;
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

public final class EQOFactory {

    public static final int BATCH_SIZE = 10;
    public static final double RANDOM_CALL_PROB = 0.5;

    private EQOFactory() {
        // prevent instantiation
    }

    static <M extends RegularAutomaton<?, String, ?, ?, ?> & SuffixOutput<String, D>, D, T extends CLIEQOracle.OutputTransformer<String, D> & StdInEQOracle.OutputTransformer<String, D>> EQOracleChain<M, String, D> getRegularOracles(
            Options options,
            MembershipOracle<String, D> mqo,
            InputModelSerializer<String, ? super M> serializer,
            Function<Options, T> transformerBuilder) {
        final EQOracleChain<M, String, D> chain = new EQOracleChain<>();

        for (EQOracle e : options.eqos) {
            EquivalenceOracle<? super M, String, D> eqo = switch (e) {
                case W -> new WMethodEQOracle<>(mqo,
                                                options.eqoParams.wMethod.lookahead,
                                                options.eqoParams.wMethod.expectedSize,
                                                computeBatchSize(options));
                case WP -> new WpMethodEQOracle<>(mqo,
                                                  options.eqoParams.wpMethod.lookahead,
                                                  options.eqoParams.wpMethod.expectedSize,
                                                  computeBatchSize(options));
                case RANDOM -> new RandomWordsEQOracle<>(mqo,
                                                         options.eqoParams.random.minLength,
                                                         options.eqoParams.random.maxLength,
                                                         options.eqoParams.random.maxTests,
                                                         new Random(options.eqoParams.random.seed),
                                                         computeBatchSize(options));
                case RANDOM_W -> new RandomWMethodEQOracle<>(mqo,
                                                             options.eqoParams.randomWMethod.minimalSize,
                                                             options.eqoParams.randomWMethod.rndLength,
                                                             options.eqoParams.randomWMethod.bound,
                                                             new Random(options.eqoParams.randomWMethod.seed),
                                                             computeBatchSize(options));
                case RANDOM_WP -> new RandomWpMethodEQOracle<>(mqo,
                                                               options.eqoParams.randomWpMethod.minimalSize,
                                                               options.eqoParams.randomWpMethod.rndLength,
                                                               options.eqoParams.randomWpMethod.bound,
                                                               new Random(options.eqoParams.randomWpMethod.seed),
                                                               computeBatchSize(options));
                case KWAY_S -> new KWayStateCoverEQOracle<>(mqo,
                                                            new Random(options.eqoParams.kWayState.seed),
                                                            options.eqoParams.kWayState.randomWalkLen,
                                                            options.eqoParams.kWayState.k,
                                                            options.eqoParams.kWayState.combinationMethod,
                                                            computeBatchSize(options));
                case KWAY_T -> new KWayTransitionCoverEQOracle<>(mqo,
                                                                 new Random(options.eqoParams.kWayTransition.seed),
                                                                 options.eqoParams.kWayTransition.randomWalkLen,
                                                                 options.eqoParams.kWayTransition.numGeneratePaths,
                                                                 options.eqoParams.kWayTransition.maxPathLen,
                                                                 options.eqoParams.kWayTransition.maxNumberOfSteps,
                                                                 options.eqoParams.kWayTransition.k,
                                                                 options.eqoParams.kWayTransition.optimizationMetric,
                                                                 options.eqoParams.kWayTransition.generationMethod,
                                                                 computeBatchSize(options));
                case SAMPLE -> buildSampleSetOracle(options, mqo);
                case CLI -> buildCLIOracle(options, serializer, transformerBuilder);
            };
            chain.addOracle(eqo);
        }

        return chain;
    }

    public static <M extends RegularAutomaton<?, String, ?, ?, ?> & SuffixOutput<String, Boolean>> EQOracleChain<M, String, Boolean> getRegularAcceptorOracles(
            Options options,
            MembershipOracle<String, Boolean> mqo,
            InputModelSerializer<String, M> serializer) {
        return getRegularOracles(options, mqo, serializer, AcceptorOutputTransformer::new);
    }

    public static <M extends RegularAutomaton<?, String, ?, ?, ?> & SuffixOutput<String, Word<String>>> EQOracleChain<M, String, Word<String>> getRegularOutputOracles(
            Options options,
            MembershipOracle<String, Word<String>> mqo,
            InputModelSerializer<String, M> serializer) {
        return getRegularOracles(options, mqo, serializer, WordOutputTransformer::new);
    }

    public static <M extends RegularAutomaton<?, String, ?, ?, ?> & SuffixOutput<String, Word<String>>> EQOracleChain<M, String, Word<String>> getAdaptiveOracles(
            Options options,
            AdaptiveMembershipOracle<String, String> mqo,
            InputModelSerializer<String, M> serializer) {
        return getRegularOracles(options,
                                 new Adaptive2MembershipWrapper<>(mqo),
                                 serializer,
                                 WordOutputTransformer::new);
    }

    public static EQOracleChain<NFA<?, String>, String, Boolean> getNFAOracles(Options options,
                                                                               MembershipOracle<String, Boolean> mqo,
                                                                               InputModelSerializer<String, ? super NFA<?, String>> serializer) {
        final EQOracleChain<? super DFA<?, String>, String, Boolean> chain =
                getRegularOracles(options, mqo, serializer, AcceptorOutputTransformer::new);
        final EQOracleChain<NFA<?, String>, String, Boolean> result = new EQOracleChain<>();

        for (EquivalenceOracle<? super DFA<?, String>, String, Boolean> eqo : chain.getOracles()) {
            result.addOracle((hyp, inputs) -> eqo.findCounterExample(NFAs.determinize(hyp,
                                                                                      Alphabets.fromCollection(inputs)),
                                                                     inputs));
        }

        return result;
    }

    public static EQOracleChain<SBA<?, String>, String, Boolean> getSBAOracles(Options options,
                                                                               MembershipOracle<String, Boolean> mqo,
                                                                               InputModelSerializer<String, SBA<?, String>> serializer) {
        final EQOracleChain<SBA<?, String>, String, Boolean> chain = new EQOracleChain<>();

        for (EQOracle e : options.eqos) {
            EquivalenceOracle<? super SBA<?, String>, String, Boolean> eqo = switch (e) {
                case W -> new de.learnlib.oracle.equivalence.sba.WMethodEQOracle<>(mqo,
                                                                                   options.eqoParams.wMethod.lookahead,
                                                                                   options.eqoParams.wMethod.expectedSize,
                                                                                   computeBatchSize(options));
                case RANDOM -> buildRandomWellMatchedOracle(options, mqo);
                case SAMPLE -> buildSampleSetOracle(options, mqo);
                case CLI -> buildCLIOracle(options, serializer, AcceptorOutputTransformer::new);
                default -> throw new UnsupportedCombinationException(options, e);
            };
            chain.addOracle(eqo);
        }

        return chain;
    }

    public static EQOracleChain<SPA<?, String>, String, Boolean> getSPAOracles(Options options,
                                                                               MembershipOracle<String, Boolean> mqo,
                                                                               InputModelSerializer<String, SPA<?, String>> serializer) {
        final EQOracleChain<SPA<?, String>, String, Boolean> chain = new EQOracleChain<>();

        for (EQOracle e : options.eqos) {
            EquivalenceOracle<? super SPA<?, String>, String, Boolean> eqo = switch (e) {
                case W -> new de.learnlib.oracle.equivalence.spa.WMethodEQOracle<>(mqo,
                                                                                   options.eqoParams.wMethod.lookahead,
                                                                                   options.eqoParams.wMethod.expectedSize,
                                                                                   computeBatchSize(options));
                case WP -> new de.learnlib.oracle.equivalence.spa.WpMethodEQOracle<>(mqo,
                                                                                     options.eqoParams.wpMethod.lookahead,
                                                                                     options.eqoParams.wpMethod.expectedSize,
                                                                                     computeBatchSize(options));
                case RANDOM -> buildRandomWellMatchedOracle(options, mqo);
                case SAMPLE -> buildSampleSetOracle(options, mqo);
                case CLI -> buildCLIOracle(options, serializer, AcceptorOutputTransformer::new);
                default -> throw new UnsupportedCombinationException(options, e);
            };
            chain.addOracle(eqo);
        }

        return chain;
    }

    public static EQOracleChain<SPMM<?, String, ?, String>, String, Word<String>> getSPMMOracles(Options options,
                                                                                                 MembershipOracle<String, Word<String>> mqo,
                                                                                                 InputModelSerializer<String, SPMM<?, String, ?, String>> serializer) {
        final EQOracleChain<SPMM<?, String, ?, String>, String, Word<String>> chain = new EQOracleChain<>();

        for (EQOracle e : options.eqos) {
            EquivalenceOracle<? super SPMM<?, String, ?, String>, String, Word<String>> eqo = switch (e) {
                case W -> new de.learnlib.oracle.equivalence.spmm.WMethodEQOracle<>(mqo,
                                                                                    options.eqoParams.wMethod.lookahead,
                                                                                    options.eqoParams.wMethod.expectedSize,
                                                                                    computeBatchSize(options));
                case RANDOM -> buildRandomWellMatchedOracle(options, mqo);
                case SAMPLE -> buildSampleSetOracle(options, mqo);
                case CLI -> buildCLIOracle(options, serializer, WordOutputTransformer::new);
                default -> throw new UnsupportedCombinationException(options, e);
            };
            chain.addOracle(eqo);
        }

        return chain;
    }

    public static EQOracleChain<OneSEVPA<?, String>, String, Boolean> getVPAOracles(Options options,
                                                                                    MembershipOracle<String, Boolean> mqo,
                                                                                    InputModelSerializer<String, OneSEVPA<?, String>> serializer) {
        final EQOracleChain<OneSEVPA<?, String>, String, Boolean> chain = new EQOracleChain<>();

        for (EQOracle e : options.eqos) {
            EquivalenceOracle<? super OneSEVPA<?, String>, String, Boolean> eqo = switch (e) {
                case RANDOM -> buildRandomWellMatchedOracle(options, mqo);
                case SAMPLE -> buildSampleSetOracle(options, mqo);
                case CLI -> buildCLIOracle(options, serializer, AcceptorOutputTransformer::new);
                default -> throw new UnsupportedCombinationException(options, e);
            };
            chain.addOracle(eqo);
        }

        return chain;
    }

    private static <I, D> RandomWellMatchedWordsEQOracle<I, D> buildRandomWellMatchedOracle(Options options,
                                                                                            MembershipOracle<I, D> oracle) {
        return new RandomWellMatchedWordsEQOracle<>(new Random(options.eqoParams.random.seed),
                                                    oracle,
                                                    RANDOM_CALL_PROB,
                                                    options.eqoParams.random.maxTests,
                                                    options.eqoParams.random.minLength,
                                                    options.eqoParams.random.maxLength,
                                                    computeBatchSize(options));
    }

    private static <D> SampleSetEQOracle<String, D> buildSampleSetOracle(Options options,
                                                                         MembershipOracle<String, D> oracle) {
        final List<String> samples = options.eqoParams.samples.samples;
        final SampleSetEQOracle<String, D> sampleSetOracle = new SampleSetEQOracle<>();

        if (samples != null) {

            final Pattern pattern = Pattern.compile(options.eqoParams.samples.split);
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
            Options options,
            InputModelSerializer<String, ? super A> serializer,
            Function<Options, T> transformerBuilder) {
        verifyPath(options.eqoParams.cliMethod.path);

        if (options.eqoParams.cliMethod.stdin) {
            return new StdInEQOracle<>(buildCLIEQOCommandLine(options, options.eqoParams.cliMethod.path),
                                       serializer,
                                       transformerBuilder.apply(options));
        } else {
            return new CLIEQOracle<>(buildCLIEQOCommandLine(options, options.eqoParams.cliMethod.path),
                                     serializer,
                                     transformerBuilder.apply(options));
        }
    }

    private static List<String> buildCLIEQOCommandLine(Options options, File file) {
        verifyPath(file);
        final String absolutePath = file.getAbsolutePath();
        if (options.eqoParams.cliMethod.additionalArguments == null) {
            return Collections.singletonList(absolutePath);
        } else {
            final List<String> cmd = new ArrayList<>(options.eqoParams.cliMethod.additionalArguments.size() + 1);
            cmd.add(absolutePath);
            cmd.addAll(options.eqoParams.cliMethod.additionalArguments);
            return cmd;
        }
    }

    private static void verifyPath(File file) {
        if (file == null || !file.exists()) {
            throw new IllegalArgumentException(String.format("Specified EQO '%s' does not exist", file));
        }
    }

    private static int computeBatchSize(Options options) {
        if (options.sul.size() == 1) {
            return 1;
        } else {
            return options.sul.size() * BATCH_SIZE;
        }
    }

    @FunctionalInterface
    public interface EQOCreator<M, I, D, OR> {

        EquivalenceOracle<M, I, D> create(Options options, OR oracle, InputModelSerializer<I, M> serializer);
    }

    private static final class UnsupportedCombinationException extends IllegalArgumentException {

        UnsupportedCombinationException(Options options, EQOracle eqo) {
            super(String.format("Type '%s' does not support oracle '%s'", options.type, eqo));
        }
    }

    private abstract static class AbstractOutputTransformer<D>
            implements CLIEQOracle.OutputTransformer<String, D>, StdInEQOracle.OutputTransformer<String, D> {

        protected final Pattern inputSplitter;
        protected final Pattern outputSplitter;

        private AbstractOutputTransformer(Options options) {
            final CLIMethod method = options.eqoParams.cliMethod;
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
                        "Output '%s' could not be split into two parts using '%s'.",
                        output,
                        outputSplitter.pattern()));
            }

            return split[idx].trim();
        }
    }

    private static final class AcceptorOutputTransformer extends AbstractOutputTransformer<Boolean> {

        private AcceptorOutputTransformer(Options options) {
            super(options);
        }

        @Override
        public Boolean transformOutput(String output) {
            final String out = getInputOrOutput(output, 1);
            return Boolean.parseBoolean(out);
        }
    }

    private static final class WordOutputTransformer extends AbstractOutputTransformer<Word<String>> {

        private WordOutputTransformer(Options options) {
            super(options);
        }

        @Override
        public Word<String> transformOutput(String output) {
            final String out = getInputOrOutput(output, 1);
            return Word.fromSymbols(inputSplitter.split(out));
        }
    }

}
