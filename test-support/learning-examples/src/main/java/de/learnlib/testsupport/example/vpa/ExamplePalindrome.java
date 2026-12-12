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
package de.learnlib.testsupport.example.vpa;

import java.io.IOException;
import java.io.InputStream;

import de.learnlib.testsupport.example.DefaultLearningExample.DefaultOneSEVPALearningExample;
import net.automatalib.alphabet.VPAlphabet;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.InputModelDeserializer;
import net.automatalib.serialization.json.OneSEVPASerializationFactory;

public class ExamplePalindrome extends DefaultOneSEVPALearningExample<Character> {

    public ExamplePalindrome(VPAlphabet<Character> alphabet, OneSEVPA<?, Character> vpa) {
        super(alphabet, vpa);
    }

    public static ExamplePalindrome createExample() {

        final InputModelDeserializer<Character, OneSEVPA<?, Character>> serializer =
                OneSEVPASerializationFactory.getReader(str -> str.charAt(0));

        try (InputStream is = ExamplePalindrome.class.getResourceAsStream("/onesevpa/palindrome.json")) {
            assert is != null;
            InputModelData<Character, OneSEVPA<?, Character>> data = serializer.readModel(is);
            return new ExamplePalindrome((VPAlphabet<Character>) data.alphabet, data.model);
        } catch (IOException | FormatException e) {
            throw new IllegalStateException("Unable to load model", e);
        }
    }
}

