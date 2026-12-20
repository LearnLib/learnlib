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

import java.lang.reflect.Field;
import java.util.Objects;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.testng.Assert;
import org.testng.annotations.Test;
import picocli.CommandLine;
import picocli.CommandLine.Model.OptionSpec;
import picocli.CommandLine.Option;

public class EQOParamsTest {

    @Test
    public void testDefaultValues() throws Exception {
        EQOParams params = new EQOParams();

        testDefaultValues(params);

        for (Field f : params.getClass().getFields()) {
            if (!f.getType().isPrimitive()) {
                testDefaultValues(f.get(params));
            }
        }
    }

    private void testDefaultValues(Object object) throws Exception {

        final CommandLine cmd = new CommandLine(object.getClass());
        cmd.parseArgs();

        for (Field f : object.getClass().getFields()) {
            final Object value = f.get(object);
            final Option option = f.getAnnotation(Option.class);

            if (option != null) {
                final String label = Objects.toString(f);
                final Nullable nullable = f.getAnnotatedType().getAnnotation(Nullable.class);

                if (nullable == null) {
                    final OptionSpec optionSpec = cmd.getCommandSpec().findOption(option.names()[0]);
                    final Object converted = optionSpec.getValue();
                    Assert.assertNotNull(value, label);
                    Assert.assertEquals(value, converted, label);
                } else {
                    Assert.assertNull(value, label);
                }
            }
        }
    }
}
