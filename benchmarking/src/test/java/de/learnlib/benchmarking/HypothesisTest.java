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
package de.learnlib.benchmarking;

import de.learnlib.benchmarking.api.ExperimentsEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpointDFA;
import de.learnlib.benchmarking.entity.Kind;
import de.learnlib.benchmarking.exception.ExperimentNotFoundException;
import de.learnlib.benchmarking.exception.KindOrTypeMismatchException;
import io.avaje.http.client.HttpException;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class HypothesisTest {

    private HypothesisEndpoint<?> hypothesisEndpoint;
    private ExperimentsEndpoint experimentsEndpoint;

    @BeforeClass
    public final void initialize() {
        this.hypothesisEndpoint = ServerLifecycleListener.provide(HypothesisEndpointDFA.class);
        this.experimentsEndpoint = ServerLifecycleListener.provide(ExperimentsEndpoint.class);
    }

    @Test
    public void testFetchNonExistentHypothesis() {
        var e = Assert.expectThrows(HttpException.class, () -> this.hypothesisEndpoint.getHypothesis(-1));
        Assert.assertEquals(e.statusCode(), ExperimentNotFoundException.STATUS);
        Assert.assertEquals(e.bodyAsString(), ExperimentNotFoundException.MSG);
    }

    @Test
    public void testFetchHypothesisWithWrongKind() {
        var experiments =
                this.experimentsEndpoint.getAllExperiments().stream().filter(e -> e.kind() == Kind.LEARNER).toList();

        // testing depends on when within the suite we are being executed
        if (!experiments.isEmpty()) {
            var exp = experiments.getFirst();
            var e = Assert.expectThrows(HttpException.class, () -> hypothesisEndpoint.getHypothesis(exp.id()));
            Assert.assertEquals(e.statusCode(), KindOrTypeMismatchException.STATUS);
            Assert.assertEquals(e.bodyAsString(), KindOrTypeMismatchException.MSG);
        }
    }
}
