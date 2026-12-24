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
@Client.Import({ExperimentsEndpoint.class,
                HypothesisEndpointDFA.class,
                HypothesisEndpointNFA.class,
                HypothesisEndpointMealy.class,
                HypothesisEndpointSBA.class,
                HypothesisEndpointSPA.class,
                HypothesisEndpointSPMM.class,
                HypothesisEndpointVPA.class,
                LearnerEndpointDFA.class,
                LearnerEndpointNFA.class,
                LearnerEndpointMealy.class,
                LearnerEndpointSBA.class,
                LearnerEndpointSPA.class,
                LearnerEndpointSPMM.class,
                LearnerEndpointVPA.class,
                TesterEndpointDFA.class,
                TesterEndpointMealy.class,
                TesterEndpointVPA.class,
                RunnerEndpoint.class,
                StatisticsEndpoint.class})
package de.learnlib.benchmarking;

import de.learnlib.benchmarking.api.ExperimentsEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpointDFA;
import de.learnlib.benchmarking.api.HypothesisEndpointMealy;
import de.learnlib.benchmarking.api.HypothesisEndpointNFA;
import de.learnlib.benchmarking.api.HypothesisEndpointSBA;
import de.learnlib.benchmarking.api.HypothesisEndpointSPA;
import de.learnlib.benchmarking.api.HypothesisEndpointSPMM;
import de.learnlib.benchmarking.api.HypothesisEndpointVPA;
import de.learnlib.benchmarking.api.LearnerEndpointDFA;
import de.learnlib.benchmarking.api.LearnerEndpointMealy;
import de.learnlib.benchmarking.api.LearnerEndpointNFA;
import de.learnlib.benchmarking.api.LearnerEndpointSBA;
import de.learnlib.benchmarking.api.LearnerEndpointSPA;
import de.learnlib.benchmarking.api.LearnerEndpointSPMM;
import de.learnlib.benchmarking.api.LearnerEndpointVPA;
import de.learnlib.benchmarking.api.RunnerEndpoint;
import de.learnlib.benchmarking.api.StatisticsEndpoint;
import de.learnlib.benchmarking.api.TesterEndpointDFA;
import de.learnlib.benchmarking.api.TesterEndpointMealy;
import de.learnlib.benchmarking.api.TesterEndpointVPA;
import io.avaje.http.api.Client;
