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
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Stream;

import de.learnlib.cli.AbstractPythonTest;
import de.learnlib.cli.Application;
import de.learnlib.cli.ApplicationIT;
import de.learnlib.cli.option.Options;
import de.learnlib.cli.util.AcceptorNullOracle;
import de.learnlib.cli.util.AdaptiveNullOracle;
import de.learnlib.cli.util.TransducerNullOracle;
import de.learnlib.cli.util.Util;
import de.learnlib.factory.EQOFactory;
import de.learnlib.factory.option.EQOParams;
import de.learnlib.factory.option.EQOParams.CLIMethod;
import de.learnlib.factory.option.EQOracle;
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
import net.automatalib.alphabet.Alphabet;
import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.automaton.UniversalDeterministicAutomaton.RegularAutomaton;
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.automaton.procedural.SBA;
import net.automatalib.automaton.procedural.SPA;
import net.automatalib.automaton.procedural.SPMM;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.common.util.random.RandomUtil;
import net.automatalib.serialization.InputModelSerializer;
import net.automatalib.util.automaton.conformance.KWayStateCoverTestsIterator.CombinationMethod;
import net.automatalib.util.automaton.conformance.KWayTransitionCoverTestsIterator.GenerationMethod;
import net.automatalib.util.automaton.conformance.KWayTransitionCoverTestsIterator.OptimizationMetric;
import net.automatalib.word.Word;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;
import picocli.CommandLine;

public class EQOFactoryTest extends AbstractPythonTest {

    private final CommandLine cmd;
    private final String cliAccPath;
    private final String stdinAccPath;
    private final String cliOutputPath;
    private final String stdinOutputPath;

    public EQOFactoryTest() throws URISyntaxException {
        cmd = new CommandLine(new Application());
        cmd.setErr(new PrintWriter(OutputStream.nullOutputStream()));

        cliAccPath = resourceToPath("/eqo/cli_acc.py");
        stdinAccPath = resourceToPath("/eqo/stdin_acc.py");
        cliOutputPath = resourceToPath("/eqo/cli_output.py");
        stdinOutputPath = resourceToPath("/eqo/stdin_output.py");
    }

    private static String resourceToPath(String resource) throws URISyntaxException {
        final URL url = EQOFactoryTest.class.getResource(resource);
        Assert.assertNotNull(url);

        final URI uri = url.toURI();
        Assert.assertNotNull(uri);

        return Path.of(uri).toAbsolutePath().toString();
    }

    @Test
    public void testRegularEQOs() {
        final Set<EQOracle> remaining = EnumSet.allOf(EQOracle.class);
        final Options options = buildOptions(remaining,
                                             EQOracle.SAMPLE,
                                             EQOracle.RANDOM,
                                             EQOracle.KWAY_S,
                                             EQOracle.W,
                                             EQOracle.RANDOM_WP,
                                             EQOracle.KWAY_T,
                                             EQOracle.CLI,
                                             EQOracle.WP,
                                             EQOracle.RANDOM_W);

        final EQOracleChain<? extends RegularAutomaton<?, String, ?, ?, ?>, String, Boolean> chain =
                EQOFactory.getRegularAcceptorOracles(options.eqos,
                                                     options.eqoParams,
                                                     new AcceptorNullOracle(),
                                                     new MockSerializer<>());
        var oracles = chain.getOracles();

        Assert.assertEquals(oracles.size(), 9);

        Assert.assertTrue(oracles.get(0) instanceof SampleSetEQOracle);
        Assert.assertTrue(oracles.get(1) instanceof RandomWordsEQOracle);
        Assert.assertTrue(oracles.get(2) instanceof KWayStateCoverEQOracle);
        Assert.assertTrue(oracles.get(3) instanceof WMethodEQOracle);
        Assert.assertTrue(oracles.get(4) instanceof RandomWpMethodEQOracle);
        Assert.assertTrue(oracles.get(5) instanceof KWayTransitionCoverEQOracle);
        Assert.assertTrue(oracles.get(6) instanceof CLIEQOracle);
        Assert.assertTrue(oracles.get(7) instanceof WpMethodEQOracle);
        Assert.assertTrue(oracles.get(8) instanceof RandomWMethodEQOracle);

        Assert.assertTrue(remaining.isEmpty());
    }

    @Test
    public void testAdaptiveEQOs() {
        final Set<EQOracle> remaining = EnumSet.allOf(EQOracle.class);
        final Options options = buildOptions(remaining,
                                             EQOracle.SAMPLE,
                                             EQOracle.CLI,
                                             EQOracle.RANDOM,
                                             EQOracle.KWAY_S,
                                             EQOracle.W,
                                             EQOracle.RANDOM_WP,
                                             EQOracle.KWAY_T,
                                             EQOracle.WP,
                                             EQOracle.RANDOM_W);

        final EQOracleChain<? extends RegularAutomaton<?, String, ?, ?, ?>, String, Word<String>> chain =
                EQOFactory.getAdaptiveOracles(options.eqos,
                                              options.eqoParams,
                                              new AdaptiveNullOracle(),
                                              new MockSerializer<>());
        var oracles = chain.getOracles();

        Assert.assertEquals(oracles.size(), 9);

        Assert.assertTrue(oracles.get(0) instanceof SampleSetEQOracle);
        Assert.assertTrue(oracles.get(1) instanceof CLIEQOracle);
        Assert.assertTrue(oracles.get(2) instanceof RandomWordsEQOracle);
        Assert.assertTrue(oracles.get(3) instanceof KWayStateCoverEQOracle);
        Assert.assertTrue(oracles.get(4) instanceof WMethodEQOracle);
        Assert.assertTrue(oracles.get(5) instanceof RandomWpMethodEQOracle);
        Assert.assertTrue(oracles.get(6) instanceof KWayTransitionCoverEQOracle);
        Assert.assertTrue(oracles.get(7) instanceof WpMethodEQOracle);
        Assert.assertTrue(oracles.get(8) instanceof RandomWMethodEQOracle);

        Assert.assertTrue(remaining.isEmpty());
    }

    @Test
    public void testNFAEQOs() {
        final Set<EQOracle> remaining = EnumSet.allOf(EQOracle.class);
        final Options options = buildOptions(remaining,
                                             EQOracle.SAMPLE,
                                             EQOracle.RANDOM,
                                             EQOracle.KWAY_S,
                                             EQOracle.W,
                                             EQOracle.RANDOM_WP,
                                             EQOracle.KWAY_T,
                                             EQOracle.WP,
                                             EQOracle.RANDOM_W,
                                             EQOracle.CLI);

        final EQOracleChain<NFA<?, String>, String, Boolean> chain = EQOFactory.getNFAOracles(options.eqos,
                                                                                              options.eqoParams,
                                                                                              new AcceptorNullOracle(),
                                                                                              new MockSerializer<>());
        var oracles = chain.getOracles();

        Assert.assertEquals(oracles.size(), 9);
        Assert.assertTrue(remaining.isEmpty());
    }

    @Test
    public void testSBAEQOs() {
        final Set<EQOracle> remaining = EnumSet.allOf(EQOracle.class);
        final Options options = buildOptions(remaining, EQOracle.SAMPLE, EQOracle.RANDOM, EQOracle.CLI, EQOracle.W);

        final EQOracleChain<SBA<?, String>, String, Boolean> chain = EQOFactory.getSBAOracles(options.eqos,
                                                                                              options.eqoParams,
                                                                                              new AcceptorNullOracle(),
                                                                                              new MockSerializer<>());
        var oracles = chain.getOracles();

        Assert.assertEquals(oracles.size(), 4);
        Assert.assertTrue(oracles.get(0) instanceof SampleSetEQOracle);
        Assert.assertTrue(oracles.get(1) instanceof RandomWellMatchedWordsEQOracle);
        Assert.assertTrue(oracles.get(2) instanceof CLIEQOracle);
        Assert.assertTrue(oracles.get(3) instanceof de.learnlib.oracle.equivalence.sba.WMethodEQOracle);

        for (EQOracle oracle : remaining) {
            final Options opt = buildOptions(remaining, oracle);
            Assert.assertThrows(() -> EQOFactory.getSBAOracles(opt.eqos,
                                                               opt.eqoParams,
                                                               new AcceptorNullOracle(),
                                                               new MockSerializer<>()));
        }
    }

    @Test
    public void testSPAEQOs() {
        final Set<EQOracle> remaining = EnumSet.allOf(EQOracle.class);
        final Options options =
                buildOptions(remaining, EQOracle.CLI, EQOracle.SAMPLE, EQOracle.WP, EQOracle.RANDOM, EQOracle.W);

        final EQOracleChain<SPA<?, String>, String, Boolean> chain = EQOFactory.getSPAOracles(options.eqos,
                                                                                              options.eqoParams,
                                                                                              new AcceptorNullOracle(),
                                                                                              new MockSerializer<>());
        var oracles = chain.getOracles();

        Assert.assertEquals(oracles.size(), 5);
        Assert.assertTrue(oracles.get(0) instanceof CLIEQOracle);
        Assert.assertTrue(oracles.get(1) instanceof SampleSetEQOracle);
        Assert.assertTrue(oracles.get(2) instanceof de.learnlib.oracle.equivalence.spa.WpMethodEQOracle);
        Assert.assertTrue(oracles.get(3) instanceof RandomWellMatchedWordsEQOracle);
        Assert.assertTrue(oracles.get(4) instanceof de.learnlib.oracle.equivalence.spa.WMethodEQOracle);

        for (EQOracle oracle : remaining) {
            final Options opt = buildOptions(remaining, oracle);
            Assert.assertThrows(() -> EQOFactory.getSPAOracles(opt.eqos,
                                                               opt.eqoParams,
                                                               new AcceptorNullOracle(),
                                                               new MockSerializer<>()));
        }
    }

    @Test
    public void testSPMMEQOs() {
        final Set<EQOracle> remaining = EnumSet.allOf(EQOracle.class);
        final Options options = buildOptions(remaining, EQOracle.SAMPLE, EQOracle.RANDOM, EQOracle.W, EQOracle.CLI);

        final EQOracleChain<SPMM<?, String, ?, String>, String, Word<String>> chain =
                EQOFactory.getSPMMOracles(options.eqos,
                                          options.eqoParams,
                                          new TransducerNullOracle(),
                                          new MockSerializer<>());
        var oracles = chain.getOracles();

        Assert.assertEquals(oracles.size(), 4);
        Assert.assertTrue(oracles.get(0) instanceof SampleSetEQOracle);
        Assert.assertTrue(oracles.get(1) instanceof RandomWellMatchedWordsEQOracle);
        Assert.assertTrue(oracles.get(2) instanceof de.learnlib.oracle.equivalence.spmm.WMethodEQOracle);
        Assert.assertTrue(oracles.get(3) instanceof CLIEQOracle);

        for (EQOracle oracle : remaining) {
            final Options opt = buildOptions(remaining, oracle);
            Assert.assertThrows(() -> EQOFactory.getSPMMOracles(opt.eqos,
                                                                opt.eqoParams,
                                                                new TransducerNullOracle(),
                                                                new MockSerializer<>()));
        }
    }

    @Test
    public void testVPAEQOs() {
        final Set<EQOracle> remaining = EnumSet.allOf(EQOracle.class);
        final Options options = buildOptions(remaining, EQOracle.SAMPLE, EQOracle.CLI, EQOracle.RANDOM);

        final EQOracleChain<OneSEVPA<?, String>, String, Boolean> chain = EQOFactory.getVPAOracles(options.eqos,
                                                                                                   options.eqoParams,
                                                                                                   new AcceptorNullOracle(),
                                                                                                   new MockSerializer<>());
        var oracles = chain.getOracles();

        Assert.assertEquals(oracles.size(), 3);
        Assert.assertTrue(oracles.get(0) instanceof SampleSetEQOracle);
        Assert.assertTrue(oracles.get(1) instanceof CLIEQOracle);
        Assert.assertTrue(oracles.get(2) instanceof RandomWellMatchedWordsEQOracle);

        for (EQOracle oracle : remaining) {
            final Options opt = buildOptions(remaining, oracle);
            Assert.assertThrows(() -> EQOFactory.getVPAOracles(opt.eqos,
                                                               opt.eqoParams,
                                                               new AcceptorNullOracle(),
                                                               new MockSerializer<>()));
        }
    }

    @Test
    public void testRegularParameters() {

        // Set up randomized options
        final Random r = new Random(42);
        final int randomBound = 1_000;
        final int batchSize = 42;
        final List<String> args = new ArrayList<>();

        args.add(ApplicationIT.STATEFUL);
        args.add(ApplicationIT.STATEFUL);
        args.add("-sa");
        Arrays.stream(EQOracle.values()).map(EQOracle::name).forEach(n -> args.add("-e" + n));

        args.add("--eqo-batch-size=" + batchSize);

        args.add("--eqo-cli-path=" + "/dev/null");
        args.add("--eqo-cli-args=" + "arg1");
        args.add("--eqo-cli-args=" + "arg2");
        args.add("--eqo-cli-stdin=" + "false");
        args.add("--eqo-cli-delim-output=" + "||");
        args.add("--eqo-cli-delim-input=" + "-");

        args.add("--eqo-kway-s-combinationMethod=" + RandomUtil.choose(r, CombinationMethod.values()));
        args.add("--eqo-kway-s-k=" + r.nextInt(randomBound));
        args.add("--eqo-kway-s-randomWalkLen=" + r.nextInt(randomBound));
        args.add("--eqo-kway-s-seed=" + r.nextInt(randomBound));

        args.add("--eqo-kway-t-randomWalkLen=" + r.nextInt(randomBound));
        args.add("--eqo-kway-t-numGeneratePaths=" + r.nextInt(randomBound));
        args.add("--eqo-kway-t-maxPathLen=" + r.nextInt(randomBound));
        args.add("--eqo-kway-t-maxNumberOfSteps=" + r.nextInt(randomBound));
        args.add("--eqo-kway-t-k=" + r.nextInt(randomBound));
        args.add("--eqo-kway-t-optimizationMetric=" + RandomUtil.choose(r, OptimizationMetric.values()));
        args.add("--eqo-kway-t-generationMethod=" + RandomUtil.choose(r, GenerationMethod.values()));
        args.add("--eqo-kway-t-seed=" + r.nextInt(randomBound));

        args.add("--eqo-random-minLength=" + r.nextInt(randomBound));
        args.add("--eqo-random-maxLength=" + r.nextInt(randomBound));
        args.add("--eqo-random-maxTests=" + r.nextInt(randomBound));
        args.add("--eqo-random-seed=" + r.nextInt(randomBound));

        args.add("--eqo-random-w-minimalSize=" + r.nextInt(randomBound));
        args.add("--eqo-random-w-rndLength=" + r.nextInt(randomBound));
        args.add("--eqo-random-w-bound=" + r.nextInt(randomBound));
        args.add("--eqo-random-w-seed=" + r.nextInt(randomBound));

        args.add("--eqo-random-wp-minimalSize=" + r.nextInt(randomBound));
        args.add("--eqo-random-wp-rndLength=" + r.nextInt(randomBound));
        args.add("--eqo-random-wp-bound=" + r.nextInt(randomBound));
        args.add("--eqo-random-wp-seed=" + r.nextInt(randomBound));

        args.add("--eqo-w-lookahead=" + r.nextInt(randomBound));
        args.add("--eqo-w-expectedSize=" + r.nextInt(randomBound));

        args.add("--eqo-wp-lookahead=" + r.nextInt(randomBound));
        args.add("--eqo-wp-expectedSize=" + r.nextInt(randomBound));

        final Options options = Util.parseOptions(cmd, args.toArray(new String[0]));

        // Mock constructors and spy on calls
        final AcceptorNullOracle oracle = new AcceptorNullOracle();
        final MockSerializer<?> mockSerializer = new MockSerializer<>();
        final MockTransformer<String, Boolean> mockTransformer = new MockTransformer<>();

        final List<Object> kWaySArgs = new ArrayList<>();
        final List<Object> kWayTArgs = new ArrayList<>();
        final List<Object> randomArgs = new ArrayList<>();
        final List<Object> randomWArgs = new ArrayList<>();
        final List<Object> randomWpArgs = new ArrayList<>();
        final List<Object> wArgs = new ArrayList<>();
        final List<Object> wpArgs = new ArrayList<>();
        final List<Object> cliArgs = new ArrayList<>();

        try (MockedConstruction<?> kWayS = Mockito.mockConstruction(KWayStateCoverEQOracle.class,
                                                                    (mock, context) -> kWaySArgs.addAll(context.arguments()));
             MockedConstruction<?> kWayT = Mockito.mockConstruction(KWayTransitionCoverEQOracle.class,
                                                                    (mock, context) -> kWayTArgs.addAll(context.arguments()));
             MockedConstruction<?> random = Mockito.mockConstruction(RandomWordsEQOracle.class,
                                                                     (mock, context) -> randomArgs.addAll(context.arguments()));
             MockedConstruction<?> randomW = Mockito.mockConstruction(RandomWMethodEQOracle.class,
                                                                      (mock, context) -> randomWArgs.addAll(context.arguments()));
             MockedConstruction<?> randomWp = Mockito.mockConstruction(RandomWpMethodEQOracle.class,
                                                                       (mock, context) -> randomWpArgs.addAll(context.arguments()));
             MockedConstruction<?> sample = Mockito.mockConstruction(SampleSetEQOracle.class);
             MockedConstruction<?> w = Mockito.mockConstruction(WMethodEQOracle.class,
                                                                (mock, context) -> wArgs.addAll(context.arguments()));
             MockedConstruction<?> wp = Mockito.mockConstruction(WpMethodEQOracle.class,
                                                                 (mock, context) -> wpArgs.addAll(context.arguments()));
             MockedConstruction<?> cli = Mockito.mockConstruction(CLIEQOracle.class,
                                                                  (mock, context) -> cliArgs.addAll(context.arguments()))) {

            EQOFactory.getRegularOracles(options.eqos,
                                         options.eqoParams,
                                         oracle,
                                         mockSerializer,
                                         opt -> mockTransformer);

            Assert.assertEquals(kWayS.constructed().size(), 1);
            Assert.assertEquals(kWayT.constructed().size(), 1);
            Assert.assertEquals(random.constructed().size(), 1);
            Assert.assertEquals(randomW.constructed().size(), 1);
            Assert.assertEquals(randomWp.constructed().size(), 1);
            Assert.assertEquals(sample.constructed().size(), 1);
            Assert.assertEquals(w.constructed().size(), 1);
            Assert.assertEquals(wp.constructed().size(), 1);
            Assert.assertEquals(cli.constructed().size(), 1);
        }

        // Validate

        // KWayStateCoverEQOracle
        Assert.assertEquals(kWaySArgs.size(), 6);
        Assert.assertSame(kWaySArgs.get(0), oracle);
        // compare seeds by sampling a value from the random object
        Assert.assertEquals(((Random) kWaySArgs.get(1)).nextInt(randomBound),
                            new Random(options.eqoParams.kWayState.seed).nextInt(randomBound));
        Assert.assertEquals(kWaySArgs.get(2), options.eqoParams.kWayState.randomWalkLen);
        Assert.assertEquals(kWaySArgs.get(3), options.eqoParams.kWayState.k);
        Assert.assertEquals(kWaySArgs.get(4), options.eqoParams.kWayState.combinationMethod);
        Assert.assertEquals(kWaySArgs.get(5), batchSize);

        // KWayTransitionCoverEQOracle
        Assert.assertEquals(kWayTArgs.size(), 10);
        Assert.assertSame(kWayTArgs.get(0), oracle);
        // compare seeds by sampling a value from the random object
        Assert.assertEquals(((Random) kWayTArgs.get(1)).nextInt(randomBound),
                            new Random(options.eqoParams.kWayTransition.seed).nextInt(randomBound));
        Assert.assertEquals(kWayTArgs.get(2), options.eqoParams.kWayTransition.randomWalkLen);
        Assert.assertEquals(kWayTArgs.get(3), options.eqoParams.kWayTransition.numGeneratePaths);
        Assert.assertEquals(kWayTArgs.get(4), options.eqoParams.kWayTransition.maxPathLen);
        Assert.assertEquals(kWayTArgs.get(5), options.eqoParams.kWayTransition.maxNumberOfSteps);
        Assert.assertEquals(kWayTArgs.get(6), options.eqoParams.kWayTransition.k);
        Assert.assertEquals(kWayTArgs.get(7), options.eqoParams.kWayTransition.optimizationMetric);
        Assert.assertEquals(kWayTArgs.get(8), options.eqoParams.kWayTransition.generationMethod);
        Assert.assertEquals(kWayTArgs.get(9), batchSize);

        // RandomWordsEQOracle
        Assert.assertEquals(randomArgs.size(), 6);
        Assert.assertSame(randomArgs.get(0), oracle);
        Assert.assertEquals(randomArgs.get(1), options.eqoParams.random.minLength);
        Assert.assertEquals(randomArgs.get(2), options.eqoParams.random.maxLength);
        Assert.assertEquals(randomArgs.get(3), options.eqoParams.random.maxTests);
        // compare seeds by sampling a value from the random object
        Assert.assertEquals(((Random) randomArgs.get(4)).nextInt(randomBound),
                            new Random(options.eqoParams.random.seed).nextInt(randomBound));
        Assert.assertEquals(randomArgs.get(5), batchSize);

        // RandomWMethodEQOracle
        Assert.assertEquals(randomWArgs.size(), 6);
        Assert.assertSame(randomWArgs.get(0), oracle);
        Assert.assertEquals(randomWArgs.get(1), options.eqoParams.randomWMethod.minimalSize);
        Assert.assertEquals(randomWArgs.get(2), options.eqoParams.randomWMethod.rndLength);
        Assert.assertEquals(randomWArgs.get(3), options.eqoParams.randomWMethod.bound);
        // compare seeds by sampling a value from the random object
        Assert.assertEquals(((Random) randomWArgs.get(4)).nextInt(randomBound),
                            new Random(options.eqoParams.randomWMethod.seed).nextInt(randomBound));
        Assert.assertEquals(randomWArgs.get(5), batchSize);

        // RandomWpMethodEQOracle
        Assert.assertEquals(randomWpArgs.size(), 6);
        Assert.assertSame(randomWArgs.get(0), oracle);
        Assert.assertEquals(randomWpArgs.get(1), options.eqoParams.randomWpMethod.minimalSize);
        Assert.assertEquals(randomWpArgs.get(2), options.eqoParams.randomWpMethod.rndLength);
        Assert.assertEquals(randomWpArgs.get(3), options.eqoParams.randomWpMethod.bound);
        // compare seeds by sampling a value from the random object
        Assert.assertEquals(((Random) randomWpArgs.get(4)).nextInt(randomBound),
                            new Random(options.eqoParams.randomWpMethod.seed).nextInt(randomBound));
        Assert.assertEquals(randomWpArgs.get(5), batchSize);

        // WMethodEQOracle
        Assert.assertEquals(wArgs.size(), 4);
        Assert.assertSame(wArgs.get(0), oracle);
        Assert.assertEquals(wArgs.get(1), options.eqoParams.wMethod.lookahead);
        Assert.assertEquals(wArgs.get(2), options.eqoParams.wMethod.expectedSize);
        Assert.assertEquals(wArgs.get(3), batchSize);

        // WpMethodEQOracle
        Assert.assertEquals(wpArgs.size(), 4);
        Assert.assertSame(wpArgs.get(0), oracle);
        Assert.assertEquals(wpArgs.get(1), options.eqoParams.wpMethod.lookahead);
        Assert.assertEquals(wpArgs.get(2), options.eqoParams.wpMethod.expectedSize);
        Assert.assertEquals(wpArgs.get(3), batchSize);

        // CLIEQOracle
        Assert.assertEquals(cliArgs.size(), 3);
        Assert.assertEquals(options.eqoParams.cliMethod.additionalArguments.size(), 2);
        Assert.assertEquals(cliArgs.get(0),
                            Arrays.asList(options.eqoParams.cliMethod.path.getPath(),
                                          options.eqoParams.cliMethod.additionalArguments.get(0),
                                          options.eqoParams.cliMethod.additionalArguments.get(1)));
        Assert.assertSame(cliArgs.get(1), mockSerializer);
        Assert.assertSame(cliArgs.get(2), mockTransformer);
    }

    @Test
    public void testSBAParameters() {

        // Set up randomized options
        final Random r = new Random(42);
        final int randomBound = 1_000;
        final int batchSize = 42;
        final List<String> args = new ArrayList<>();

        args.add(ApplicationIT.STATEFUL);
        args.add(ApplicationIT.STATEFUL);
        args.add("-sa");
        Stream.of(EQOracle.RANDOM, EQOracle.SAMPLE, EQOracle.W, EQOracle.CLI)
              .map(EQOracle::name)
              .forEach(n -> args.add("-e" + n));

        args.add("--eqo-batch-size=" + batchSize);

        args.add("--eqo-random-minLength=" + r.nextInt(randomBound));
        args.add("--eqo-random-maxLength=" + r.nextInt(randomBound));
        args.add("--eqo-random-maxTests=" + r.nextInt(randomBound));
        args.add("--eqo-random-seed=" + r.nextInt(randomBound));

        args.add("--eqo-w-lookahead=" + r.nextInt(randomBound));
        args.add("--eqo-w-expectedSize=" + r.nextInt(randomBound));

        args.add("--eqo-cli-path=" + "/dev/null");
        args.add("--eqo-cli-stdin=" + "true");

        final Options options = Util.parseOptions(cmd, args.toArray(new String[0]));

        // Mock constructors and spy on calls
        final AcceptorNullOracle oracle = new AcceptorNullOracle();
        final MockSerializer<SBA<?, String>> mockSerializer = new MockSerializer<>();

        final List<Object> randomArgs = new ArrayList<>();
        final List<Object> wArgs = new ArrayList<>();
        final List<Object> cliArgs = new ArrayList<>();

        try (MockedConstruction<?> random = Mockito.mockConstruction(RandomWellMatchedWordsEQOracle.class,
                                                                     (mock, context) -> randomArgs.addAll(context.arguments()));
             MockedConstruction<?> sample = Mockito.mockConstruction(SampleSetEQOracle.class);
             MockedConstruction<?> w = Mockito.mockConstruction(de.learnlib.oracle.equivalence.sba.WMethodEQOracle.class,
                                                                (mock, context) -> wArgs.addAll(context.arguments()));
             MockedConstruction<?> cli = Mockito.mockConstruction(StdInEQOracle.class,
                                                                  (mock, context) -> cliArgs.addAll(context.arguments()))) {

            EQOFactory.getSBAOracles(options.eqos, options.eqoParams, oracle, mockSerializer);

            Assert.assertEquals(random.constructed().size(), 1);
            Assert.assertEquals(sample.constructed().size(), 1);
            Assert.assertEquals(w.constructed().size(), 1);
            Assert.assertEquals(cli.constructed().size(), 1);
        }

        // Validate

        // RandomWellMatchedWordsEQOracle
        Assert.assertEquals(randomArgs.size(), 7);
        // compare seeds by sampling a value from the random object
        Assert.assertEquals(((Random) randomArgs.get(0)).nextInt(randomBound),
                            new Random(options.eqoParams.random.seed).nextInt(randomBound));
        Assert.assertSame(randomArgs.get(1), oracle);
        Assert.assertEquals(randomArgs.get(2), EQOFactory.RANDOM_CALL_PROB);
        Assert.assertEquals(randomArgs.get(3), options.eqoParams.random.maxTests);
        Assert.assertEquals(randomArgs.get(4), options.eqoParams.random.minLength);
        Assert.assertEquals(randomArgs.get(5), options.eqoParams.random.maxLength);
        Assert.assertEquals(randomArgs.get(6), batchSize);

        // WMethodEQOracle
        Assert.assertEquals(wArgs.size(), 4);
        Assert.assertSame(wArgs.get(0), oracle);
        Assert.assertEquals(wArgs.get(1), options.eqoParams.wMethod.lookahead);
        Assert.assertEquals(wArgs.get(2), options.eqoParams.wMethod.expectedSize);
        Assert.assertEquals(wArgs.get(3), batchSize);

        // StdInOracle
        Assert.assertEquals(cliArgs.size(), 3);
        Assert.assertEquals(cliArgs.get(0), Collections.singletonList(options.eqoParams.cliMethod.path.getPath()));
        Assert.assertSame(cliArgs.get(1), mockSerializer);
        // transformer is an internal implementation
    }

    @Test
    public void testSPAParameters() {

        // Set up randomized options
        final Random r = new Random(42);
        final int randomBound = 1_000;
        final int batchSize = 42;
        final List<String> args = new ArrayList<>();

        args.add(ApplicationIT.STATEFUL);
        args.add(ApplicationIT.STATEFUL);
        args.add("-sa");
        Stream.of(EQOracle.RANDOM, EQOracle.SAMPLE, EQOracle.W, EQOracle.WP, EQOracle.CLI)
              .map(EQOracle::name)
              .forEach(n -> args.add("-e" + n));

        args.add("--eqo-batch-size=" + batchSize);

        args.add("--eqo-random-minLength=" + r.nextInt(randomBound));
        args.add("--eqo-random-maxLength=" + r.nextInt(randomBound));
        args.add("--eqo-random-maxTests=" + r.nextInt(randomBound));
        args.add("--eqo-random-seed=" + r.nextInt(randomBound));

        args.add("--eqo-w-lookahead=" + r.nextInt(randomBound));
        args.add("--eqo-w-expectedSize=" + r.nextInt(randomBound));

        args.add("--eqo-wp-lookahead=" + r.nextInt(randomBound));
        args.add("--eqo-wp-expectedSize=" + r.nextInt(randomBound));

        args.add("--eqo-cli-path=" + "/dev/null");
        args.add("--eqo-cli-stdin=" + "true");

        final Options options = Util.parseOptions(cmd, args.toArray(new String[0]));

        // Mock constructors and spy on calls
        final AcceptorNullOracle oracle = new AcceptorNullOracle();
        final MockSerializer<SPA<?, String>> mockSerializer = new MockSerializer<>();

        final List<Object> randomArgs = new ArrayList<>();
        final List<Object> wArgs = new ArrayList<>();
        final List<Object> wpArgs = new ArrayList<>();
        final List<Object> cliArgs = new ArrayList<>();

        try (MockedConstruction<?> random = Mockito.mockConstruction(RandomWellMatchedWordsEQOracle.class,
                                                                     (mock, context) -> randomArgs.addAll(context.arguments()));
             MockedConstruction<?> sample = Mockito.mockConstruction(SampleSetEQOracle.class);
             MockedConstruction<?> w = Mockito.mockConstruction(de.learnlib.oracle.equivalence.spa.WMethodEQOracle.class,
                                                                (mock, context) -> wArgs.addAll(context.arguments()));
             MockedConstruction<?> wp = Mockito.mockConstruction(de.learnlib.oracle.equivalence.spa.WpMethodEQOracle.class,
                                                                 (mock, context) -> wpArgs.addAll(context.arguments()));
             MockedConstruction<?> cli = Mockito.mockConstruction(StdInEQOracle.class,
                                                                  (mock, context) -> cliArgs.addAll(context.arguments()))) {

            EQOFactory.getSPAOracles(options.eqos, options.eqoParams, oracle, mockSerializer);

            Assert.assertEquals(random.constructed().size(), 1);
            Assert.assertEquals(sample.constructed().size(), 1);
            Assert.assertEquals(w.constructed().size(), 1);
            Assert.assertEquals(wp.constructed().size(), 1);
            Assert.assertEquals(cli.constructed().size(), 1);
        }

        // Validate

        // RandomWellMatchedWordsEQOracle
        Assert.assertEquals(randomArgs.size(), 7);
        // compare seeds by sampling a value from the random object
        Assert.assertEquals(((Random) randomArgs.get(0)).nextInt(randomBound),
                            new Random(options.eqoParams.random.seed).nextInt(randomBound));
        Assert.assertSame(randomArgs.get(1), oracle);
        Assert.assertEquals(randomArgs.get(2), EQOFactory.RANDOM_CALL_PROB);
        Assert.assertEquals(randomArgs.get(3), options.eqoParams.random.maxTests);
        Assert.assertEquals(randomArgs.get(4), options.eqoParams.random.minLength);
        Assert.assertEquals(randomArgs.get(5), options.eqoParams.random.maxLength);
        Assert.assertEquals(randomArgs.get(6), batchSize);

        // WMethodEQOracle
        Assert.assertEquals(wArgs.size(), 4);
        Assert.assertSame(wArgs.get(0), oracle);
        Assert.assertEquals(wArgs.get(1), options.eqoParams.wMethod.lookahead);
        Assert.assertEquals(wArgs.get(2), options.eqoParams.wMethod.expectedSize);
        Assert.assertEquals(wArgs.get(3), batchSize);

        // WpMethodEQOracle
        Assert.assertEquals(wpArgs.size(), 4);
        Assert.assertSame(wpArgs.get(0), oracle);
        Assert.assertEquals(wpArgs.get(1), options.eqoParams.wpMethod.lookahead);
        Assert.assertEquals(wpArgs.get(2), options.eqoParams.wpMethod.expectedSize);
        Assert.assertEquals(wpArgs.get(3), batchSize);

        // StdInOracle
        Assert.assertEquals(cliArgs.size(), 3);
        Assert.assertEquals(cliArgs.get(0), Collections.singletonList(options.eqoParams.cliMethod.path.getPath()));
        Assert.assertSame(cliArgs.get(1), mockSerializer);
        // transformer is an internal implementation
    }

    @Test
    public void testSPMMParameters() {
        // Set up randomized options
        final Random r = new Random(42);
        final int randomBound = 1_000;
        final int batchSize = 42;
        final List<String> args = new ArrayList<>();

        args.add(ApplicationIT.STATEFUL);
        args.add(ApplicationIT.STATEFUL);
        args.add("-sa");
        Stream.of(EQOracle.RANDOM, EQOracle.SAMPLE, EQOracle.W, EQOracle.CLI)
              .map(EQOracle::name)
              .forEach(n -> args.add("-e" + n));

        args.add("--eqo-batch-size=" + batchSize);

        args.add("--eqo-random-minLength=" + r.nextInt(randomBound));
        args.add("--eqo-random-maxLength=" + r.nextInt(randomBound));
        args.add("--eqo-random-maxTests=" + r.nextInt(randomBound));
        args.add("--eqo-random-seed=" + r.nextInt(randomBound));

        args.add("--eqo-w-lookahead=" + r.nextInt(randomBound));
        args.add("--eqo-w-expectedSize=" + r.nextInt(randomBound));

        args.add("--eqo-cli-path=" + "/dev/null");

        final Options options = Util.parseOptions(cmd, args.toArray(new String[0]));

        // Mock constructors and spy on calls
        final TransducerNullOracle oracle = new TransducerNullOracle();
        final MockSerializer<SPMM<?, String, ?, String>> mockSerializer = new MockSerializer<>();

        final List<Object> randomArgs = new ArrayList<>();
        final List<Object> wArgs = new ArrayList<>();
        final List<Object> cliArgs = new ArrayList<>();

        try (MockedConstruction<?> random = Mockito.mockConstruction(RandomWellMatchedWordsEQOracle.class,
                                                                     (mock, context) -> randomArgs.addAll(context.arguments()));
             MockedConstruction<?> sample = Mockito.mockConstruction(SampleSetEQOracle.class);
             MockedConstruction<?> w = Mockito.mockConstruction(de.learnlib.oracle.equivalence.spmm.WMethodEQOracle.class,
                                                                (mock, context) -> wArgs.addAll(context.arguments()));
             MockedConstruction<?> cli = Mockito.mockConstruction(CLIEQOracle.class,
                                                                  (mock, context) -> cliArgs.addAll(context.arguments()))) {

            EQOFactory.getSPMMOracles(options.eqos, options.eqoParams, oracle, mockSerializer);

            Assert.assertEquals(random.constructed().size(), 1);
            Assert.assertEquals(sample.constructed().size(), 1);
            Assert.assertEquals(w.constructed().size(), 1);
            Assert.assertEquals(cli.constructed().size(), 1);
        }

        // Validate

        // RandomWellMatchedWordsEQOracle
        Assert.assertEquals(randomArgs.size(), 7);
        // compare seeds by sampling a value from the random object
        Assert.assertEquals(((Random) randomArgs.get(0)).nextInt(randomBound),
                            new Random(options.eqoParams.random.seed).nextInt(randomBound));
        Assert.assertSame(randomArgs.get(1), oracle);
        Assert.assertEquals(randomArgs.get(2), EQOFactory.RANDOM_CALL_PROB);
        Assert.assertEquals(randomArgs.get(3), options.eqoParams.random.maxTests);
        Assert.assertEquals(randomArgs.get(4), options.eqoParams.random.minLength);
        Assert.assertEquals(randomArgs.get(5), options.eqoParams.random.maxLength);
        Assert.assertEquals(randomArgs.get(6), options.eqoParams.batchSize);

        // WMethodEQOracle
        Assert.assertEquals(wArgs.size(), 4);
        Assert.assertSame(wArgs.get(0), oracle);
        Assert.assertEquals(wArgs.get(1), options.eqoParams.wMethod.lookahead);
        Assert.assertEquals(wArgs.get(2), options.eqoParams.wMethod.expectedSize);
        Assert.assertEquals(wArgs.get(3), batchSize);

        // CLIOracle
        Assert.assertEquals(cliArgs.size(), 3);
        Assert.assertEquals(cliArgs.get(0), Collections.singletonList(options.eqoParams.cliMethod.path.getPath()));
        Assert.assertSame(cliArgs.get(1), mockSerializer);
        // transformer is an internal implementation
    }

    @Test
    public void testMissingCLIPath() {
        final Options options = new Options();
        options.eqos = Collections.singletonList(EQOracle.CLI);

        Assert.assertThrows(IllegalArgumentException.class, () -> testAcceptor(options));

        options.eqoParams = new EQOParams();
        options.eqoParams.cliMethod = new CLIMethod();
        options.eqoParams.cliMethod.path = new File("/does/not/exist.py");

        Assert.assertThrows(IllegalArgumentException.class, () -> testAcceptor(options));
    }

    @Test
    public void testAcceptorOutputTransformer() {
        final Options options = new Options();
        options.eqos = Collections.singletonList(EQOracle.CLI);
        options.eqoParams = new EQOParams();
        options.eqoParams.cliMethod = new CLIMethod();
        options.eqoParams.cliMethod.path = new File(AbstractPythonTest.PROGRAM);
        options.eqoParams.cliMethod.additionalArguments = Collections.singletonList(cliAccPath);
        options.eqoParams.cliMethod.stdin = false;

        testAcceptor(options);

        options.eqoParams.cliMethod.additionalArguments = Collections.singletonList(stdinAccPath);
        options.eqoParams.cliMethod.stdin = true;

        testAcceptor(options);
    }

    @Test
    public void testWordOutputTransformer() {
        final Options options = new Options();
        options.eqos = Collections.singletonList(EQOracle.CLI);
        options.eqoParams = new EQOParams();
        options.eqoParams.cliMethod = new CLIMethod();
        options.eqoParams.cliMethod.path = new File(AbstractPythonTest.PROGRAM);
        options.eqoParams.cliMethod.additionalArguments = Collections.singletonList(cliOutputPath);
        options.eqoParams.cliMethod.stdin = false;

        testWordOutput(options);

        options.eqoParams.cliMethod.additionalArguments = Collections.singletonList(stdinOutputPath);
        options.eqoParams.cliMethod.stdin = true;

        testWordOutput(options);
    }

    @Test
    public void testFaultyOutputTransformer() {
        final Options options = new Options();
        options.eqos = Collections.singletonList(EQOracle.CLI);
        options.eqoParams = new EQOParams();
        options.eqoParams.cliMethod = new CLIMethod();
        options.eqoParams.cliMethod.path = new File(AbstractPythonTest.PROGRAM);
        options.eqoParams.cliMethod.inputDelimiter = "-";
        options.eqoParams.cliMethod.outputDelimiter = "/";

        options.eqoParams.cliMethod.additionalArguments = Collections.singletonList(cliAccPath);
        options.eqoParams.cliMethod.stdin = false;

        var eqo = EQOFactory.getRegularAcceptorOracles(options.eqos,
                                                       options.eqoParams,
                                                       new AcceptorNullOracle(),
                                                       new FaultyMockSerializer<>());
        var ce = eqo.findCounterExample(null, Collections.emptyList());

        Assert.assertNull(ce);

        options.eqoParams.cliMethod.additionalArguments = Collections.singletonList(stdinAccPath);
        options.eqoParams.cliMethod.stdin = true;

        eqo = EQOFactory.getRegularAcceptorOracles(options.eqos,
                                                   options.eqoParams,
                                                   new AcceptorNullOracle(),
                                                   new FaultyMockSerializer<>());
        ce = eqo.findCounterExample(null, Collections.emptyList());

        Assert.assertNull(ce);
    }

    private void testAcceptor(Options options) {
        options.eqoParams.cliMethod.inputDelimiter = "-";
        options.eqoParams.cliMethod.outputDelimiter = "\\|";

        final var alphabet = Alphabets.closedCharStringRange('a', 'c');
        var eqo = EQOFactory.getRegularAcceptorOracles(options.eqos,
                                                       options.eqoParams,
                                                       new AcceptorNullOracle(),
                                                       new MockSerializer<>());
        var ce = eqo.findCounterExample(null, alphabet);

        Assert.assertNotNull(ce);
        Assert.assertEquals(ce.getInput(), alphabet);
        Assert.assertEquals(ce.getOutput(), false);

        options.eqoParams.cliMethod.inputDelimiter = " ";

        eqo = EQOFactory.getRegularAcceptorOracles(options.eqos,
                                                   options.eqoParams,
                                                   new AcceptorNullOracle(),
                                                   new MockSerializer<>());
        ce = eqo.findCounterExample(null, alphabet);

        Assert.assertNotNull(ce);
        Assert.assertEquals(ce.length(), 1);
        Assert.assertEquals(ce.getInput().getSymbol(0), "a-b-c");
        Assert.assertFalse(ce.getOutput());

        options.eqoParams.cliMethod.outputDelimiter = "/";

        final var finalEQO = EQOFactory.getRegularAcceptorOracles(options.eqos,
                                                                  options.eqoParams,
                                                                  new AcceptorNullOracle(),
                                                                  new MockSerializer<>());
        Assert.assertThrows(IllegalArgumentException.class, () -> finalEQO.findCounterExample(null, alphabet));
    }

    private void testWordOutput(Options options) {
        options.eqoParams.cliMethod.inputDelimiter = "-";
        options.eqoParams.cliMethod.outputDelimiter = "\\|";

        final var alphabet = Alphabets.closedCharStringRange('a', 'd');
        var eqo = EQOFactory.getRegularOutputOracles(options.eqos,
                                                     options.eqoParams,
                                                     new TransducerNullOracle(),
                                                     new MockSerializer<>());
        var ce = eqo.findCounterExample(null, alphabet);

        Assert.assertNotNull(ce);
        Assert.assertEquals(ce.getInput(), alphabet);
        Assert.assertEquals(ce.getOutput().asList(), alphabet.reversed());

        options.eqoParams.cliMethod.inputDelimiter = " ";

        eqo = EQOFactory.getRegularOutputOracles(options.eqos,
                                                 options.eqoParams,
                                                 new TransducerNullOracle(),
                                                 new MockSerializer<>());
        ce = eqo.findCounterExample(null, alphabet);

        Assert.assertNotNull(ce);
        Assert.assertEquals(ce.length(), 1);
        Assert.assertEquals(ce.getInput().getSymbol(0), "a-b-c-d");
        Assert.assertEquals(ce.getOutput().getSymbol(0), "d-c-b-a");

        options.eqoParams.cliMethod.outputDelimiter = "/";

        final var finalEQO = EQOFactory.getRegularOutputOracles(options.eqos,
                                                                options.eqoParams,
                                                                new TransducerNullOracle(),
                                                                new MockSerializer<>());
        Assert.assertThrows(IllegalArgumentException.class, () -> finalEQO.findCounterExample(null, alphabet));
    }

    private Options buildOptions(Set<EQOracle> remaining, EQOracle... oracles) {

        final int offset = 3;
        final String[] args = new String[oracles.length + offset];

        args[0] = ApplicationIT.STATELESS;
        args[1] = "-sa";
        args[2] = "--eqo-cli-path=" + cliAccPath;

        for (int i = 0; i < oracles.length; i++) {
            EQOracle oracle = oracles[i];
            remaining.remove(oracle);
            args[i + offset] = "-e" + oracle.name();
        }

        return Util.parseOptions(cmd, args);
    }

    private static final class MockSerializer<M> implements InputModelSerializer<String, M> {

        @Override
        public void writeModel(OutputStream os, M model, Alphabet<String> alphabet) throws IOException {
            os.write("mock-model-format".getBytes(StandardCharsets.UTF_8));
        }
    }

    private static final class FaultyMockSerializer<M> implements InputModelSerializer<String, M> {

        @Override
        public void writeModel(OutputStream os, M model, Alphabet<String> alphabet) throws IOException {
            os.write("faulty-model-format".getBytes(StandardCharsets.UTF_8));
        }
    }

    private static final class MockTransformer<I, D>
            implements CLIEQOracle.OutputTransformer<I, D>, StdInEQOracle.OutputTransformer<I, D> {

        @Override
        public Word<I> transformInput(String output) {
            return Word.epsilon();
        }

        @Override
        public D transformOutput(String output) {
            return null;
        }
    }
}
