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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import de.learnlib.factory.option.Format;
import de.learnlib.factory.util.Util;
import net.automatalib.alphabet.Alphabet;
import net.automatalib.automaton.fsa.DFA;
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.automaton.fsa.impl.CompactDFA;
import net.automatalib.automaton.fsa.impl.CompactNFA;
import net.automatalib.automaton.procedural.SBA;
import net.automatalib.automaton.procedural.SPA;
import net.automatalib.automaton.procedural.SPMM;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.automaton.transducer.impl.CompactMealy;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.serialization.InputModelSerializer;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class SerializerFactoryTest {

    @DataProvider(name = "dfa")
    private static Object[][] dfaConfigs() {
        final Object[][] result = new Object[Format.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Format value : Format.values()) {
            result[value.ordinal()] = switch (value) {
                case AUT -> new Object[] {value, "/ser/dfa.aut"};
                case BA -> new Object[] {value, "/ser/dfa.ba"};
                case DOT -> new Object[] {value, "/ser/dfa.dot"};
                case JSON -> new Object[] {value, "/ser/dfa.json"};
                case LEARNLIBV2 -> new Object[] {value, "/ser/dfa.lv2"};
                case MATA -> new Object[] {value, "/ser/dfa.mata"};
                case SAF -> new Object[] {value, "/ser/dfa.saf"};
                case TAF -> new Object[] {value, "/ser/dfa.taf"};
            };
        }

        return result;
    }

    @Test(dataProvider = "dfa")
    public void testDFASerializers(Format format, String resource) throws IOException {
        final InputModelSerializer<String, DFA<?, String>> dfaSerializer = SerializerFactory.getDFASerializer(format);
        final CompactDFA<String> dfa = Util.getExampleDFA();

        testSerializer(dfaSerializer, dfa, dfa.getInputAlphabet(), resource);
    }

    @DataProvider(name = "mealy")
    private static Object[][] mealyConfigs() {
        final Object[][] result = new Object[Format.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Format value : Format.values()) {
            result[value.ordinal()] = switch (value) {
                case AUT, BA, LEARNLIBV2, MATA -> new Object[] {value, null};
                case DOT -> new Object[] {value, "/ser/mealy.dot"};
                case JSON -> new Object[] {value, "/ser/mealy.json"};
                case SAF -> new Object[] {value, "/ser/mealy.saf"};
                case TAF -> new Object[] {value, "/ser/mealy.taf"};
            };
        }

        return result;
    }

    @Test(dataProvider = "mealy")
    public void testMealySerializers(Format format, @Nullable String resource) throws IOException {
        if (resource == null) {
            Assert.assertThrows(UnsupportedCombinationException.class,
                                () -> SerializerFactory.getMealySerializer(format));
        } else {
            final InputModelSerializer<String, MealyMachine<?, String, ?, String>> mealySerializer =
                    SerializerFactory.getMealySerializer(format);
            final CompactMealy<String, String> mealy = Util.getExampleMealy();

            testSerializer(mealySerializer, mealy, mealy.getInputAlphabet(), resource);
        }
    }

    @DataProvider(name = "nfa")
    private static Object[][] nfaConfigs() {
        final Object[][] result = new Object[Format.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Format value : Format.values()) {
            result[value.ordinal()] = switch (value) {
                case AUT -> new Object[] {value, "/ser/nfa.aut"};
                case BA -> new Object[] {value, "/ser/nfa.ba"};
                case DOT -> new Object[] {value, "/ser/nfa.dot"};
                case JSON -> new Object[] {value, "/ser/nfa.json"};
                case LEARNLIBV2, TAF -> new Object[] {value, null};
                case MATA -> new Object[] {value, "/ser/nfa.mata"};
                case SAF -> new Object[] {value, "/ser/nfa.saf"};
            };
        }

        return result;
    }

    @Test(dataProvider = "nfa")
    public void testNFASerializers(Format format, @Nullable String resource) throws IOException {
        if (resource == null) {
            Assert.assertThrows(UnsupportedCombinationException.class,
                                () -> SerializerFactory.getNFASerializer(format));
        } else {
            final InputModelSerializer<String, NFA<?, String>> nfaSerializer =
                    SerializerFactory.getNFASerializer(format);
            final CompactNFA<String> nfa = Util.getExampleNFA();

            testSerializer(nfaSerializer, nfa, nfa.getInputAlphabet(), resource);
        }
    }

    @DataProvider(name = "sba")
    private static Object[][] sbaConfigs() {
        final Object[][] result = new Object[Format.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Format value : Format.values()) {
            result[value.ordinal()] = switch (value) {
                case AUT, BA, LEARNLIBV2, MATA, SAF, TAF -> new Object[] {value, null};
                case DOT -> new Object[] {value, "/ser/sba.dot"};
                case JSON -> new Object[] {value, "/ser/sba.json"};
            };
        }

        return result;
    }

    @Test(dataProvider = "sba")
    public void testSBASerializers(Format format, @Nullable String resource) throws IOException {
        if (resource == null) {
            Assert.assertThrows(UnsupportedCombinationException.class,
                                () -> SerializerFactory.getSBASerializer(format));
        } else {
            final InputModelSerializer<String, SBA<?, String>> sbaSerializer =
                    SerializerFactory.getSBASerializer(format);
            final SBA<?, String> sba = Util.getExampleSBA();

            testSerializer(sbaSerializer, sba, sba.getInputAlphabet(), resource);
        }
    }

    @DataProvider(name = "spa")
    private static Object[][] spaConfigs() {
        final Object[][] result = new Object[Format.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Format value : Format.values()) {
            result[value.ordinal()] = switch (value) {
                case AUT, BA, LEARNLIBV2, MATA, SAF, TAF -> new Object[] {value, null};
                case DOT -> new Object[] {value, "/ser/spa.dot"};
                case JSON -> new Object[] {value, "/ser/spa.json"};
            };
        }

        return result;
    }

    @Test(dataProvider = "spa")
    public void testSPASerializers(Format format, @Nullable String resource) throws IOException {
        if (resource == null) {
            Assert.assertThrows(UnsupportedCombinationException.class,
                                () -> SerializerFactory.getSPASerializer(format));
        } else {
            final InputModelSerializer<String, SPA<?, String>> spaSerializer =
                    SerializerFactory.getSPASerializer(format);
            final SPA<?, String> spa = Util.getExampleSPA();

            testSerializer(spaSerializer, spa, spa.getInputAlphabet(), resource);
        }
    }

    @DataProvider(name = "spmm")
    private static Object[][] spmmConfigs() {
        final Object[][] result = new Object[Format.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Format value : Format.values()) {
            result[value.ordinal()] = switch (value) {
                case AUT, BA, LEARNLIBV2, MATA, SAF, TAF -> new Object[] {value, null};
                case DOT -> new Object[] {value, "/ser/spmm.dot"};
                case JSON -> new Object[] {value, "/ser/spmm.json"};
            };
        }

        return result;
    }

    @Test(dataProvider = "spmm")
    public void testSPMMSerializers(Format format, @Nullable String resource) throws IOException {
        if (resource == null) {
            Assert.assertThrows(UnsupportedCombinationException.class,
                                () -> SerializerFactory.getSPMMSerializer(format));
        } else {
            final InputModelSerializer<String, SPMM<?, String, ?, String>> spmmSerializer =
                    SerializerFactory.getSPMMSerializer(format);
            final SPMM<?, String, ?, String> spmm = Util.getExampleSPMM();

            testSerializer(spmmSerializer, spmm, spmm.getInputAlphabet(), resource);
        }
    }

    @DataProvider(name = "vpa")
    private static Object[][] vpaConfigs() {
        final Object[][] result = new Object[Format.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Format value : Format.values()) {
            result[value.ordinal()] = switch (value) {
                case AUT, BA, LEARNLIBV2, MATA, SAF, TAF -> new Object[] {value, null};
                case DOT -> new Object[] {value, "/ser/vpa.dot"};
                case JSON -> new Object[] {value, "/ser/vpa.json"};
            };
        }

        return result;
    }

    @Test(dataProvider = "vpa")
    public void testVPASerializers(Format format, @Nullable String resource) throws IOException {
        if (resource == null) {
            Assert.assertThrows(UnsupportedCombinationException.class,
                                () -> SerializerFactory.getVPASerializer(format));
        } else {
            final InputModelSerializer<String, OneSEVPA<?, String>> vpaSerializer =
                    SerializerFactory.getVPASerializer(format);
            final OneSEVPA<?, String> vpa = Util.getExampleVPA();

            testSerializer(vpaSerializer, vpa, vpa.getInputAlphabet(), resource);
        }
    }

    private <I, M> void testSerializer(InputModelSerializer<I, M> serializer,
                                       M model,
                                       Alphabet<I> alphabet,
                                       String resource) throws IOException {
        try (ByteArrayOutputStream actual = new ByteArrayOutputStream();
             ByteArrayOutputStream expected = new ByteArrayOutputStream();
             InputStream is = SerializerFactoryTest.class.getResourceAsStream(resource)) {

            serializer.writeModel(actual, model, alphabet);

            Assert.assertNotNull(is);
            is.transferTo(expected);

            Assert.assertEquals(actual.toString(), expected.toString(), resource);
        }
    }

}
