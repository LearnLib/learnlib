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

import de.learnlib.oracle.EquivalenceOracle;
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

/**
 * Supported {@link EquivalenceOracle} implementations.
 */
public enum EQOracle {

    /**
     * The type for {@link CLIEQOracle}s.
     */
    @Ignore CLI,
    /**
     * The type for {@link KWayStateCoverEQOracle}s.
     */
    KWAY_S,
    /**
     * The type for {@link KWayTransitionCoverEQOracle}s.
     */
    KWAY_T,
    /**
     * The type for {@link RandomWordsEQOracle}s and {@link RandomWellMatchedWordsEQOracle}s.
     */
    RANDOM,
    /**
     * The type for {@link RandomWMethodEQOracle}s.
     */
    RANDOM_W,
    /**
     * The type for {@link RandomWpMethodEQOracle}s.
     */
    RANDOM_WP,
    /**
     * The type for {@link SampleSetEQOracle}s.
     */
    SAMPLE,
    /**
     * The type for {@link WMethodEQOracle}s, {@link de.learnlib.oracle.equivalence.sba.WMethodEQOracle}s,
     * {@link de.learnlib.oracle.equivalence.spa.WMethodEQOracle}s, and
     * {@link de.learnlib.oracle.equivalence.spmm.WMethodEQOracle}s.
     */
    W,
    /**
     * The type for {@link WpMethodEQOracle}s and {@link de.learnlib.oracle.equivalence.spa.WpMethodEQOracle}s.
     */
    WP
}
