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

import java.io.File;
import java.util.Collections;
import java.util.List;

import de.learnlib.oracle.MembershipOracle;
import de.learnlib.oracle.equivalence.CLIEQOracle;
import de.learnlib.oracle.equivalence.KWayStateCoverEQOracle;
import de.learnlib.oracle.equivalence.KWayTransitionCoverEQOracle;
import de.learnlib.oracle.equivalence.RandomWMethodEQOracle;
import de.learnlib.oracle.equivalence.RandomWordsEQOracle;
import de.learnlib.oracle.equivalence.RandomWpMethodEQOracle;
import de.learnlib.oracle.equivalence.SampleSetEQOracle;
import de.learnlib.oracle.equivalence.WMethodEQOracle;
import de.learnlib.oracle.equivalence.WpMethodEQOracle;
import de.learnlib.oracle.equivalence.vpa.RandomWellMatchedWordsEQOracle;
import io.avaje.jsonb.Json.Ignore;
import net.automatalib.util.automaton.conformance.KWayStateCoverTestsIterator.CombinationMethod;
import net.automatalib.util.automaton.conformance.KWayTransitionCoverTestsIterator.GenerationMethod;
import net.automatalib.util.automaton.conformance.KWayTransitionCoverTestsIterator.OptimizationMetric;
import org.checkerframework.checker.nullness.qual.Nullable;
import picocli.CommandLine.ArgGroup;
import picocli.CommandLine.Option;

/**
 * Parameters for equivalence oracle configurations.
 */
public class EQOParams {

    /**
     * The batch size to use when constructing batches for the {@link MembershipOracle}s.
     */
    @Option(names = "--eqo-batch-size",
            paramLabel = "<int>",
            defaultValue = "1",
            descriptionKey = "param.eqo.batch.size")
    public int batchSize = 1;
    /**
     * Configuration for {@link CLIEQOracle}s.
     */
    @Ignore
    @ArgGroup(validate = false)
    public CLIMethod cliMethod = new CLIMethod();
    /**
     * Configuration for {@link KWayStateCoverEQOracle}s.
     */
    @ArgGroup(validate = false)
    public KWayStateMethod kWayState = new KWayStateMethod();
    /**
     * Configuration for {@link KWayTransitionCoverEQOracle}s.
     */
    @ArgGroup(validate = false)
    public KWayTransitionMethod kWayTransition = new KWayTransitionMethod();
    /**
     * Configuration for {@link RandomWordsEQOracle}s and {@link RandomWellMatchedWordsEQOracle}s.
     */
    @ArgGroup(validate = false)
    public RandomMethod random = new RandomMethod();
    /**
     * Configuration for {@link RandomWMethodEQOracle}s.
     */
    @ArgGroup(validate = false)
    public RandomWMethod randomWMethod = new RandomWMethod();
    /**
     * Configuration for {@link RandomWpMethodEQOracle}s.
     */
    @ArgGroup(validate = false)
    public RandomWpMethod randomWpMethod = new RandomWpMethod();
    /**
     * Configuration for {@link SampleSetEQOracle}s.
     */
    @ArgGroup(validate = false)
    public Samples samples = new Samples();
    /**
     * Configuration for {@link WMethodEQOracle}s, {@link de.learnlib.oracle.equivalence.sba.WMethodEQOracle}s,
     * {@link de.learnlib.oracle.equivalence.spa.WMethodEQOracle}s, and
     * {@link de.learnlib.oracle.equivalence.spmm.WMethodEQOracle}s.
     */
    @ArgGroup(validate = false)
    public WMethod wMethod = new WMethod();
    /**
     * Configuration for {@link WpMethodEQOracle}s and {@link de.learnlib.oracle.equivalence.spa.WpMethodEQOracle}s.
     */
    @ArgGroup(validate = false)
    public WpMethod wpMethod = new WpMethod();

    public static class CLIMethod {

        @Option(names = "--eqo-cli-path", paramLabel = "<path>", descriptionKey = "param.eqo.cli.path")
        public @Nullable File path;

        @Option(names = "--eqo-cli-args", paramLabel = "<string>", descriptionKey = "param.eqo.cli.additionalArguments")
        public List<String> additionalArguments = Collections.emptyList();

        @Option(names = "--eqo-cli-stdin", defaultValue = "false", descriptionKey = "param.eqo.cli.stdin")
        public boolean stdin;

        @Option(names = "--eqo-cli-delim-output",
                defaultValue = "/",
                paramLabel = "<string>",
                descriptionKey = "param.eqo.cli.delim.output")
        public String outputDelimiter = "/";

        @Option(names = "--eqo-cli-delim-input",
                defaultValue = "\\s",
                paramLabel = "<string>",
                descriptionKey = "param.eqo.cli.delim.input")
        public String inputDelimiter = "\\s";
    }

    public static class KWayStateMethod {

        @Option(names = "--eqo-kway-s-k",
                defaultValue = "2",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.kway-s.k")
        public int k = 2;

        @Option(names = "--eqo-kway-s-randomWalkLen",
                defaultValue = "20",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.kway-s.randomWalkLen")
        public int randomWalkLen = 20;

        @Option(names = "--eqo-kway-s-combinationMethod",
                defaultValue = "PERMUTATIONS",
                paramLabel = "<method>",
                descriptionKey = "param.eqo.kway-s.combinationMethod")
        public CombinationMethod combinationMethod = CombinationMethod.PERMUTATIONS;

        @Option(names = "--eqo-kway-s-seed",
                defaultValue = "42",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.kway-s.seed")
        public int seed = 42;
    }

    public static class KWayTransitionMethod {

        @Option(names = "--eqo-kway-t-k",
                defaultValue = "2",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.kway-t.k")
        public int k = 2;

        @Option(names = "--eqo-kway-t-randomWalkLen",
                defaultValue = "10",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.kway-t.randomWalkLen")
        public int randomWalkLen = 10;

        @Option(names = "--eqo-kway-t-numGeneratePaths",
                defaultValue = "100",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.kway-t.numGeneratePaths")
        public int numGeneratePaths = 100;

        @Option(names = "--eqo-kway-t-maxPathLen",
                defaultValue = "50",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.kway-t.maxPathLen")
        public int maxPathLen = 50;

        @Option(names = "--eqo-kway-t-maxNumberOfSteps",
                defaultValue = "100",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.kway-t.maxNumberOfSteps")
        public int maxNumberOfSteps = 100;

        @Option(names = "--eqo-kway-t-optimizationMetric",
                defaultValue = "STEPS",
                paramLabel = "<metric>",
                descriptionKey = "param.eqo.kway-t.optimizationMetric")
        public OptimizationMetric optimizationMetric = OptimizationMetric.STEPS;

        @Option(names = "--eqo-kway-t-generationMethod",
                defaultValue = "RANDOM",
                paramLabel = "<method>",
                descriptionKey = "param.eqo.kway-t.generationMethod")
        public GenerationMethod generationMethod = GenerationMethod.RANDOM;

        @Option(names = "--eqo-kway-t-seed",
                defaultValue = "42",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.kway-t.seed")
        public int seed = 42;
    }

    public static class RandomMethod {

        @Option(names = "--eqo-random-callProb",
                defaultValue = "0.5",
                paramLabel = "<double>",
                descriptionKey = "param.eqo.random.callProb")
        public double callProb = 0.5;

        @Option(names = "--eqo-random-minLength",
                defaultValue = "10",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.random.minLength")
        public int minLength = 10;

        @Option(names = "--eqo-random-maxLength",
                defaultValue = "20",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.random.maxLength")
        public int maxLength = 20;

        @Option(names = "--eqo-random-maxTests",
                defaultValue = "100",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.random.maxTests")
        public int maxTests = 100;

        @Option(names = "--eqo-random-seed",
                defaultValue = "42",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.random.seed")
        public int seed = 42;
    }

    public static class RandomWMethod {

        @Option(names = "--eqo-random-w-minimalSize",
                defaultValue = "0",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.random-w.minimalSize")
        public int minimalSize;

        @Option(names = "--eqo-random-w-rndLength",
                defaultValue = "5",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.random-w.rndLength")
        public int rndLength = 5;

        @Option(names = "--eqo-random-w-bound",
                defaultValue = "100",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.random-w.bound")
        public int bound = 100;

        @Option(names = "--eqo-random-w-seed",
                defaultValue = "42",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.random-w.seed")
        public int seed = 42;
    }

    public static class RandomWpMethod {

        @Option(names = "--eqo-random-wp-minimalSize",
                defaultValue = "0",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.random-wp.minimalSize")
        public int minimalSize;

        @Option(names = "--eqo-random-wp-rndLength",
                defaultValue = "5",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.random-wp.rndLength")
        public int rndLength = 5;

        @Option(names = "--eqo-random-wp-bound",
                defaultValue = "100",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.random-wp.bound")
        public int bound = 100;

        @Option(names = "--eqo-random-wp-seed",
                defaultValue = "42",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.random-wp.seed")
        public int seed = 42;
    }

    public static class Samples {

        @Option(names = "--eqo-sample", paramLabel = "<string>", descriptionKey = "param.eqo.sample")
        public List<String> samples = Collections.emptyList();

        @Option(names = "--eqo-sample-split",
                defaultValue = "\\s",
                paramLabel = "<string>",
                descriptionKey = "param.eqo.sample.split")
        public String split = "\\s";
    }

    public static class WMethod {

        @Option(names = "--eqo-w-lookahead",
                defaultValue = "2",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.w.lookahead")
        public int lookahead = 2;

        @Option(names = "--eqo-w-expectedSize",
                defaultValue = "5",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.w.expectedSize")
        public int expectedSize = 5;
    }

    public static class WpMethod {

        @Option(names = "--eqo-wp-lookahead",
                defaultValue = "2",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.wp.lookahead")
        public int lookahead = 2;

        @Option(names = "--eqo-wp-expectedSize",
                defaultValue = "5",
                paramLabel = "<int>",
                descriptionKey = "param.eqo.wp.expectedSize")
        public int expectedSize = 5;
    }

}
