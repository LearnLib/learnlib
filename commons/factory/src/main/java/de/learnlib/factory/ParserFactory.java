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

import java.io.IOException;
import java.io.InputStream;
import java.util.function.Function;

import de.learnlib.factory.option.Format;
import de.learnlib.factory.option.Type;
import net.automatalib.automaton.fsa.DFA;
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.automaton.fsa.impl.CompactNFA;
import net.automatalib.automaton.procedural.SBA;
import net.automatalib.automaton.procedural.SPA;
import net.automatalib.automaton.procedural.SPMM;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.serialization.ba.BAParsers;
import net.automatalib.serialization.dot.DOTParsers;
import net.automatalib.serialization.json.DFASerializationFactory;
import net.automatalib.serialization.json.MealySerializationFactory;
import net.automatalib.serialization.json.NFASerializationFactory;
import net.automatalib.serialization.json.OneSEVPASerializationFactory;
import net.automatalib.serialization.json.SBASerializationFactory;
import net.automatalib.serialization.json.SPASerializationFactory;
import net.automatalib.serialization.json.SPMMSerializationFactory;
import net.automatalib.serialization.mata.parser.MataNFAParser;
import net.automatalib.serialization.taf.parser.TAFParsers;
import net.automatalib.ts.simple.SimpleTS;

/**
 * Methods for constructing {@link InputModelDeserializer}s. {@link UnsupportedCombinationException}s may be thrown in
 * case parsers for unsupported {@link Format}s are requested.
 */
public final class ParserFactory {

    private ParserFactory() {
        // prevent instantiation
    }

    public static InputModelDeserializer<String, DFA<?, String>> getDFADeserializer(Format format) {
        final InputModelDeserializer<String, ? extends DFA<?, String>> deserializer = switch (format) {
            case BA -> BAParsers.dfa();
            case DOT -> DOTParsers.dfa();
            case JSON -> DFASerializationFactory.getReader();
            case TAF -> TAFParsers.dfa();
            default -> throw new UnsupportedCombinationException(buildErrorMsg(format, Type.DFA));
        };
        return new GenericWrapper<>(deserializer);
    }

    public static InputModelDeserializer<String, MealyMachine<?, String, ?, String>> getMealyDeserializer(Format format) {
        final InputModelDeserializer<String, ? extends MealyMachine<?, String, ?, String>> deserializer =
                switch (format) {
                    case DOT -> DOTParsers.mealy();
                    case JSON -> MealySerializationFactory.getReader();
                    case TAF -> TAFParsers.mealy();
                    default -> throw new UnsupportedCombinationException(buildErrorMsg(format, Type.MEALY));
                };
        return new GenericWrapper<>(deserializer);
    }

    public static InputModelDeserializer<String, NFA<?, String>> getNFADeserializer(Format format) {
        final InputModelDeserializer<String, ? extends NFA<?, String>> deserializer = switch (format) {
            case BA -> BAParsers.nfa();
            case DOT -> DOTParsers.nfa();
            case JSON -> NFASerializationFactory.getReader();
            case MATA -> new MataNFAParser<>(new CompactNFA.Creator<>(), Function.identity());
            default -> throw new UnsupportedCombinationException(buildErrorMsg(format, Type.NFA));
        };
        return new GenericWrapper<>(deserializer);
    }

    public static InputModelDeserializer<String, SBA<?, String>> getSBADeserializer(Format format) {
        if (format == Format.JSON) {
            return SBASerializationFactory.getReader();
        }
        throw new UnsupportedCombinationException(buildErrorMsg(format, Type.SBA));
    }

    public static InputModelDeserializer<String, SPA<?, String>> getSPADeserializer(Format format) {
        if (format == Format.JSON) {
            return SPASerializationFactory.getReader();
        }
        throw new UnsupportedCombinationException(buildErrorMsg(format, Type.SPA));
    }

    public static InputModelDeserializer<String, SPMM<?, String, ?, String>> getSPMMDeserializer(Format format) {
        if (format == Format.JSON) {
            return SPMMSerializationFactory.getReader();
        }
        throw new UnsupportedCombinationException(buildErrorMsg(format, Type.SPMM));
    }

    public static InputModelDeserializer<String, OneSEVPA<?, String>> getVPADeserializer(Format format) {
        if (format == Format.JSON) {
            return OneSEVPASerializationFactory.getReader();
        }
        throw new UnsupportedCombinationException(buildErrorMsg(format, Type.VPA));
    }

    private static String buildErrorMsg(Format format, Type type) {
        return String.format("Type '%s' cannot be read from '%s' format", type, format);
    }

    private static final class GenericWrapper<I, M extends SimpleTS<?, I>> implements InputModelDeserializer<I, M> {

        private final InputModelDeserializer<I, ? extends M> delegate;

        private GenericWrapper(InputModelDeserializer<I, ? extends M> delegate) {
            this.delegate = delegate;
        }

        @Override
        public InputModelData<I, M> readModel(InputStream is) throws IOException, FormatException {
            final InputModelData<I, ? extends M> data = delegate.readModel(is);
            return new InputModelData<>(data.model, data.alphabet);
        }
    }
}
