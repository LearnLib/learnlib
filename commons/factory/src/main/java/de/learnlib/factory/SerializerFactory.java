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

import java.io.DataOutput;

import de.learnlib.factory.option.Format;
import de.learnlib.factory.option.Type;
import net.automatalib.automaton.fsa.DFA;
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.automaton.procedural.SBA;
import net.automatalib.automaton.procedural.SPA;
import net.automatalib.automaton.procedural.SPMM;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.serialization.InputModelSerializer;
import net.automatalib.serialization.aut.AUTWriter;
import net.automatalib.serialization.ba.BAWriter;
import net.automatalib.serialization.dot.DOTSerializationProvider;
import net.automatalib.serialization.json.DFASerializationFactory;
import net.automatalib.serialization.json.MealySerializationFactory;
import net.automatalib.serialization.json.NFASerializationFactory;
import net.automatalib.serialization.json.OneSEVPASerializationFactory;
import net.automatalib.serialization.json.SBASerializationFactory;
import net.automatalib.serialization.json.SPASerializationFactory;
import net.automatalib.serialization.json.SPMMSerializationFactory;
import net.automatalib.serialization.learnlibv2.LearnLibV2Serialization;
import net.automatalib.serialization.mata.writer.MataNFAWriter;
import net.automatalib.serialization.saf.SAFWriters;
import net.automatalib.serialization.taf.writer.TAFWriters;

/**
 * Methods for constricting {@link InputModelSerializer}s. {@link UnsupportedCombinationException}s may be thrown in
 * case writers for unsupported {@link Format}s are requested.
 */
public final class SerializerFactory {

    private SerializerFactory() {
        // prevent instantiation
    }

    public static <I> InputModelSerializer<I, DFA<?, I>> getDFASerializer(Format format) {
        final InputModelSerializer<I, ? super DFA<?, I>> dfaSerializer =
                SerializerFactory.getDFASerializerInternal(format);
        return dfaSerializer::writeModel;
    }

    private static <I> InputModelSerializer<I, ? super DFA<?, I>> getDFASerializerInternal(Format format) {
        return switch (format) {
            case AUT -> new AUTWriter<>();
            case BA -> new BAWriter<>();
            case DOT -> DOTSerializationProvider.forAutomaton();
            case JSON -> DFASerializationFactory.getWriter();
            case LEARNLIBV2 -> LearnLibV2Serialization.getInstance();
            case MATA -> new MataNFAWriter<>();
            case SAF -> SAFWriters.dfa();
            case TAF -> TAFWriters.dfa();
        };
    }

    public static <I> InputModelSerializer<I, MealyMachine<?, I, ?, String>> getMealySerializer(Format format) {
        return switch (format) {
            case DOT -> DOTSerializationProvider.forAutomaton();
            case JSON -> MealySerializationFactory.getWriter();
            case SAF -> SAFWriters.mealy(DataOutput::writeUTF);
            case TAF -> TAFWriters.mealy();
            default -> throw new UnsupportedCombinationException(buildErrorMsg(format, Type.MEALY));
        };
    }

    public static <I> InputModelSerializer<I, NFA<?, I>> getNFASerializer(Format format) {
        final InputModelSerializer<I, ? super NFA<?, I>> nfaSerializer =
                SerializerFactory.getNFASerializerInternal(format);
        return nfaSerializer::writeModel;
    }

    private static <I> InputModelSerializer<I, ? super NFA<?, I>> getNFASerializerInternal(Format format) {
        return switch (format) {
            case AUT -> new AUTWriter<>();
            case BA -> new BAWriter<>();
            case DOT -> DOTSerializationProvider.forAutomaton();
            case JSON -> NFASerializationFactory.getWriter();
            case MATA -> new MataNFAWriter<>();
            case SAF -> SAFWriters.nfa();
            default -> throw new UnsupportedCombinationException(buildErrorMsg(format, Type.NFA));
        };
    }

    public static <I> InputModelSerializer<I, SBA<?, I>> getSBASerializer(Format format) {
        return switch (format) {
            case DOT -> DOTSerializationProvider.forGraphViewableInput();
            case JSON -> SBASerializationFactory.getWriter();
            default -> throw new UnsupportedCombinationException(buildErrorMsg(format, Type.SBA));
        };
    }

    public static <I> InputModelSerializer<I, SPA<?, I>> getSPASerializer(Format format) {
        return switch (format) {
            case DOT -> DOTSerializationProvider.forGraphViewableInput();
            case JSON -> SPASerializationFactory.getWriter();
            default -> throw new UnsupportedCombinationException(buildErrorMsg(format, Type.SPA));
        };
    }

    public static <I, O> InputModelSerializer<I, SPMM<?, I, ?, O>> getSPMMSerializer(Format format) {
        return switch (format) {
            case DOT -> DOTSerializationProvider.forGraphViewableInput();
            case JSON -> SPMMSerializationFactory.getWriter();
            default -> throw new UnsupportedCombinationException(buildErrorMsg(format, Type.SPMM));
        };
    }

    public static <I> InputModelSerializer<I, OneSEVPA<?, I>> getVPASerializer(Format format) {
        return switch (format) {
            case DOT -> DOTSerializationProvider.forGraphViewableInput();
            case JSON -> OneSEVPASerializationFactory.getWriter();
            default -> throw new UnsupportedCombinationException(buildErrorMsg(format, Type.VPA));
        };
    }

    private static String buildErrorMsg(Format format, Type type) {
        return String.format("Type '%s' cannot be written into '%s' format", type, format);
    }
}
