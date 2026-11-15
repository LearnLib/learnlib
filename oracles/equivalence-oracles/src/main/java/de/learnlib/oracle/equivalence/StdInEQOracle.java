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
package de.learnlib.oracle.equivalence;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.StringJoiner;

import de.learnlib.oracle.EquivalenceOracle;
import de.learnlib.query.DefaultQuery;
import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.common.setting.AutomataLibProperty;
import net.automatalib.common.setting.AutomataLibSettings;
import net.automatalib.common.util.process.ProcessUtil;
import net.automatalib.serialization.InputModelSerializer;
import net.automatalib.word.Word;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * An equivalence oracle that delegates finding counterexamples to an external program via the command-line interface.
 * Responses of the binary are interpreted based on the provided output transformer.
 * <p>
 * Each call to {@link #findCounterExample(Object, Collection)} serializes the current hypothesis model according to the
 * provided {@code serializer} and all eligible input symbols according to each symbol's {@link Object#toString()}
 * method. The arguments are then passed to the program's stdin stream separated by
 * {@link AutomataLibProperty#WORD_SYMBOL_SEPARATOR}. For binaries that read inputs via program arguments, use
 * {@link CLIEQOracle} instead.
 * <p>
 * The response of the binary is passed to the provided {@code outputTransformer} whose results are used for
 * constructing the corresponding {@link DefaultQuery}.
 *
 * @param <A>
 *         automaton type
 * @param <I>
 *         input symbol type
 * @param <D>
 *         output domain type
 */
public class StdInEQOracle<A, I, D> implements EquivalenceOracle<A, I, D> {

    private static final Logger LOGGER = LoggerFactory.getLogger(StdInEQOracle.class);
    private static final String DELIMITER =
            AutomataLibSettings.getInstance().getProperty(AutomataLibProperty.WORD_SYMBOL_SEPARATOR, " ");

    private final List<String> commandLine;
    private final InputModelSerializer<I, ? super A> serializer;
    private final OutputTransformer<I, D> outputTransformer;

    /**
     * Constructor.
     *
     * @param commandLine
     *         the command line, containing the main binary and potential additional arguments
     * @param serializer
     *         serializer used to transform the current hypothesis model before passing it to the binary
     * @param outputTransformer
     *         the transformer for interpreting the program's full stdout output
     */
    public StdInEQOracle(List<String> commandLine,
                         InputModelSerializer<I, ? super A> serializer,
                         OutputTransformer<I, D> outputTransformer) {
        this.commandLine = commandLine;
        this.serializer = serializer;
        this.outputTransformer = outputTransformer;
    }

    @Override
    public @Nullable DefaultQuery<I, D> findCounterExample(A hypothesis, Collection<? extends I> inputs) {
        final StringJoiner input = new StringJoiner(DELIMITER);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            serializer.writeModel(baos, hypothesis, Alphabets.fromCollection(inputs));
            input.add(baos.toString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("ByteArrayOutputStream should never throw", e);
        }

        for (I i : inputs) {
            input.add(String.valueOf(i));
        }

        // ProcessUtil calls the stdout consumer for every line, so replicate the newlines in the output
        final StringJoiner sj = new StringJoiner(System.lineSeparator());

        try {
            LOGGER.debug("Invoking '{}' with payload '{}'", commandLine, input);
            final int exitCode =
                    ProcessUtil.invokeProcess(commandLine, new StringReader(input.toString()), sj::add, LOGGER::warn);
            LOGGER.debug("Received output '{}'", sj);

            if (exitCode != 0) {
                LOGGER.warn("Program terminated abnormally with exit code '{}'", exitCode);
            }

            if (sj.length() == 0) {
                return null;
            } else {
                final String eqOutput = sj.toString();
                final Word<I> ceIn = outputTransformer.transformInput(eqOutput);
                final D ceOut = outputTransformer.transformOutput(eqOutput);

                return new DefaultQuery<>(ceIn, ceOut);
            }
        } catch (IOException | InterruptedException e) {
            LOGGER.warn("Error while invoking process", e);
            return null;
        }
    }

    /**
     * Transformer for converting the {@link String}-based output of the CLI oracle to the
     * {@link DefaultQuery#getInput() input} and {@link DefaultQuery#getOutput() output} of a {@link DefaultQuery}.
     *
     * @param <I>
     *         input symbol type
     * @param <D>
     *         output domain type
     */
    public interface OutputTransformer<I, D> {

        /**
         * Given the complete output of the binary, returns the {@link DefaultQuery#getInput() input} of the
         * counterexample.
         *
         * @param output
         *         the output of the binary
         *
         * @return the sequence of symbols that is used as the {@link DefaultQuery#getInput() input} of the considered
         * {@link DefaultQuery}
         */
        Word<I> transformInput(String output);

        /**
         * Given the complete output of the binary, returns the {@link DefaultQuery#getOutput() output} of the
         * counterexample.
         *
         * @param output
         *         the output of the binary
         *
         * @return the response that is used as the {@link DefaultQuery#getOutput() output} of the considered
         * {@link DefaultQuery}
         */
        D transformOutput(String output);

    }
}
