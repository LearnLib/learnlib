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
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.ts.simple.SimpleTS;
import net.automatalib.util.automaton.Automata;
import net.automatalib.util.automaton.fsa.NFAs;
import net.automatalib.util.automaton.procedural.SBAs;
import net.automatalib.util.automaton.procedural.SPAs;
import net.automatalib.util.automaton.procedural.SPMMs;
import net.automatalib.util.automaton.vpa.OneSEVPAs;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class ParserFactoryTest {

    @DataProvider(name = "dfa")
    private static Object[][] dfaConfigs() {
        final Object[][] result = new Object[Format.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Format value : Format.values()) {
            result[value.ordinal()] = switch (value) {
                case AUT, LEARNLIBV2, MATA, SAF -> new Object[] {value, null};
                case BA -> new Object[] {value, "/ser/dfa.ba"};
                case DOT -> new Object[] {value, "/ser/dfa.dot"};
                case JSON -> new Object[] {value, "/ser/dfa.json"};
                case TAF -> new Object[] {value, "/ser/dfa.taf"};
            };
        }

        return result;
    }

    @Test(dataProvider = "dfa")
    public void testDFASerializers(Format format, @Nullable String resource) throws IOException, FormatException {
        if (resource == null) {
            Assert.assertThrows(UnsupportedCombinationException.class, () -> ParserFactory.getDFADeserializer(format));
        } else {
            final InputModelDeserializer<String, DFA<?, String>> dfaDeserializer =
                    ParserFactory.getDFADeserializer(format);
            final CompactDFA<String> dfa = Util.getExampleDFA();

            testDeserializer(dfaDeserializer, dfa, dfa.getInputAlphabet(), resource, Automata::testEquivalence);
        }
    }

    @DataProvider(name = "mealy")
    private static Object[][] mealyConfigs() {
        final Object[][] result = new Object[Format.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Format value : Format.values()) {
            result[value.ordinal()] = switch (value) {
                case AUT, BA, LEARNLIBV2, MATA, SAF -> new Object[] {value, null};
                case DOT -> new Object[] {value, "/ser/mealy.dot"};
                case JSON -> new Object[] {value, "/ser/mealy.json"};
                case TAF -> new Object[] {value, "/ser/mealy.taf"};
            };
        }

        return result;
    }

    @Test(dataProvider = "mealy")
    public void testMealySerializers(Format format, @Nullable String resource) throws IOException, FormatException {
        if (resource == null) {
            Assert.assertThrows(UnsupportedCombinationException.class,
                                () -> ParserFactory.getMealyDeserializer(format));
        } else {
            final InputModelDeserializer<String, MealyMachine<?, String, ?, String>> mealyDeserializer =
                    ParserFactory.getMealyDeserializer(format);
            final CompactMealy<String, String> mealy = Util.getExampleMealy();

            testDeserializer(mealyDeserializer, mealy, mealy.getInputAlphabet(), resource, Automata::testEquivalence);
        }
    }

    @DataProvider(name = "nfa")
    private static Object[][] nfaConfigs() {
        final Object[][] result = new Object[Format.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Format value : Format.values()) {
            result[value.ordinal()] = switch (value) {
                case AUT, LEARNLIBV2, SAF, TAF -> new Object[] {value, null};
                case BA -> new Object[] {value, "/ser/nfa.ba"};
                case DOT -> new Object[] {value, "/ser/nfa.dot"};
                case JSON -> new Object[] {value, "/ser/nfa.json"};
                case MATA -> new Object[] {value, "/ser/nfa.mata"};
            };
        }

        return result;
    }

    @Test(dataProvider = "nfa")
    public void testNFASerializers(Format format, @Nullable String resource) throws IOException, FormatException {
        if (resource == null) {
            Assert.assertThrows(UnsupportedCombinationException.class, () -> ParserFactory.getNFADeserializer(format));
        } else {
            final InputModelDeserializer<String, NFA<?, String>> nfaDeserializer =
                    ParserFactory.getNFADeserializer(format);
            final CompactNFA<String> nfa = Util.getExampleNFA();

            final Alphabet<String> alphabet = nfa.getInputAlphabet();
            testDeserializer(nfaDeserializer,
                             nfa,
                             alphabet,
                             resource,
                             (m1, m2, in) -> Automata.testEquivalence(NFAs.determinize(m1, alphabet),
                                                                      NFAs.determinize(m2, alphabet),
                                                                      in));
        }
    }

    @DataProvider(name = "sba")
    private static Object[][] sbaConfigs() {
        final Object[][] result = new Object[Format.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Format value : Format.values()) {
            result[value.ordinal()] = switch (value) {
                case AUT, BA, DOT, LEARNLIBV2, MATA, SAF, TAF -> new Object[] {value, null};
                case JSON -> new Object[] {value, "/ser/sba.json"};
            };
        }

        return result;
    }

    @Test(dataProvider = "sba")
    public void testSBASerializers(Format format, @Nullable String resource) throws IOException, FormatException {
        if (resource == null) {
            Assert.assertThrows(UnsupportedCombinationException.class, () -> ParserFactory.getSBADeserializer(format));
        } else {
            final InputModelDeserializer<String, SBA<?, String>> sbaDeserializer =
                    ParserFactory.getSBADeserializer(format);
            final SBA<?, String> sba = Util.getExampleSBA();

            testDeserializer(sbaDeserializer, sba, sba.getInputAlphabet(), resource, SBAs::testEquivalence);
        }
    }

    @DataProvider(name = "spa")
    private static Object[][] spaConfigs() {
        final Object[][] result = new Object[Format.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Format value : Format.values()) {
            result[value.ordinal()] = switch (value) {
                case AUT, BA, DOT, LEARNLIBV2, MATA, SAF, TAF -> new Object[] {value, null};
                case JSON -> new Object[] {value, "/ser/spa.json"};
            };
        }

        return result;
    }

    @Test(dataProvider = "spa")
    public void testSPASerializers(Format format, @Nullable String resource) throws IOException, FormatException {
        if (resource == null) {
            Assert.assertThrows(UnsupportedCombinationException.class, () -> ParserFactory.getSPADeserializer(format));
        } else {
            final InputModelDeserializer<String, SPA<?, String>> spaDeserializer =
                    ParserFactory.getSPADeserializer(format);
            final SPA<?, String> spa = Util.getExampleSPA();

            testDeserializer(spaDeserializer, spa, spa.getInputAlphabet(), resource, SPAs::testEquivalence);
        }
    }

    @DataProvider(name = "spmm")
    private static Object[][] spmmConfigs() {
        final Object[][] result = new Object[Format.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Format value : Format.values()) {
            result[value.ordinal()] = switch (value) {
                case AUT, BA, DOT, LEARNLIBV2, MATA, SAF, TAF -> new Object[] {value, null};
                case JSON -> new Object[] {value, "/ser/spmm.json"};
            };
        }

        return result;
    }

    @Test(dataProvider = "spmm")
    public void testSPMMSerializers(Format format, @Nullable String resource) throws IOException, FormatException {
        if (resource == null) {
            Assert.assertThrows(UnsupportedCombinationException.class, () -> ParserFactory.getSPMMDeserializer(format));
        } else {
            final InputModelDeserializer<String, SPMM<?, String, ?, String>> spmmDeserializer =
                    ParserFactory.getSPMMDeserializer(format);
            final SPMM<?, String, ?, String> spmm = Util.getExampleSPMM();

            testDeserializer(spmmDeserializer, spmm, spmm.getInputAlphabet(), resource, SPMMs::testEquivalence);
        }
    }

    @DataProvider(name = "vpa")
    private static Object[][] vpaConfigs() {
        final Object[][] result = new Object[Format.values().length][];

        // use for-each loop + switch case to make compiler check for completeness
        for (Format value : Format.values()) {
            result[value.ordinal()] = switch (value) {
                case AUT, BA, DOT, LEARNLIBV2, MATA, SAF, TAF -> new Object[] {value, null};
                case JSON -> new Object[] {value, "/ser/vpa.json"};
            };
        }

        return result;
    }

    @Test(dataProvider = "vpa")
    public void testVPASerializers(Format format, @Nullable String resource) throws IOException, FormatException {
        if (resource == null) {
            Assert.assertThrows(UnsupportedCombinationException.class, () -> ParserFactory.getVPADeserializer(format));
        } else {
            final InputModelDeserializer<String, OneSEVPA<?, String>> vpaDeserializer =
                    ParserFactory.getVPADeserializer(format);
            final OneSEVPA<?, String> vpa = Util.getExampleVPA();

            testDeserializer(vpaDeserializer, vpa, vpa.getInputAlphabet(), resource, OneSEVPAs::testEquivalence);
        }
    }

    private <I, M extends SimpleTS<?, I>, A extends Alphabet<I>> void testDeserializer(InputModelDeserializer<I, M> deserializer,
                                                                                       M model,
                                                                                       A alphabet,
                                                                                       String resource,
                                                                                       EQCheck<M, A> check)
            throws IOException, FormatException {
        try (InputStream is = ParserFactoryTest.class.getResourceAsStream(resource)) {

            final InputModelData<I, M> data = deserializer.readModel(is);

            Assert.assertNotNull(data);
            Assert.assertEquals(data.alphabet, alphabet);
            Assert.assertTrue(check.testEquivalence(data.model, model, alphabet));
        }
    }

    private interface EQCheck<M, A> {

        boolean testEquivalence(M hyp, M model, A inputs);
    }

}
