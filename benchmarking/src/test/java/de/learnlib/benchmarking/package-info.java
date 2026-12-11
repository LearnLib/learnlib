@Client.Import({HypothesisEndpointDFA.class,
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
                RunnerEndpoint.class,
                StatisticsEndpoint.class})
package de.learnlib.benchmarking;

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
import io.avaje.http.api.Client;
