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
package de.learnlib.benchmarking.util.runner;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.entity.DBRunnerExperiment;
import de.learnlib.benchmarking.entity.DBTesterExperiment;
import de.learnlib.benchmarking.util.service.ModelServiceDFA;
import de.learnlib.benchmarking.util.service.ModelServiceMealy;
import de.learnlib.benchmarking.util.service.ModelServiceNFA;
import de.learnlib.benchmarking.util.service.ModelServiceSBA;
import de.learnlib.benchmarking.util.service.ModelServiceSPA;
import de.learnlib.benchmarking.util.service.ModelServiceSPMM;
import de.learnlib.benchmarking.util.service.ModelServiceVPA;
import de.learnlib.factory.option.Format;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import de.learnlib.setting.LearnLibProperty;
import de.learnlib.setting.LearnLibSettings;
import io.avaje.jsonb.JsonType;
import jakarta.inject.Singleton;
import jakarta.persistence.EntityManagerFactory;
import net.automatalib.serialization.json.model.input.ProceduralInputs;
import net.automatalib.serialization.json.model.input.RegularInputs;
import net.automatalib.serialization.json.model.input.VPAInputs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
public class RunnerManager {

    static final Logger LOGGER = LoggerFactory.getLogger(RunnerManager.class);
    private static final int POOL_SIZE = LearnLibSettings.getInstance()
                                                         .getInt(LearnLibProperty.PARALLEL_POOL_SIZE,
                                                                 Math.ceilDiv(Runtime.getRuntime()
                                                                                     .availableProcessors(), 2));
    private static final ExecutorService EXECUTOR_SERVICE = Executors.newFixedThreadPool(POOL_SIZE);

    private final ModelServiceDFA modelServiceDFA;
    private final ModelServiceNFA modelServiceNFA;
    private final ModelServiceMealy modelServiceMealy;
    private final ModelServiceSBA modelServiceSBA;
    private final ModelServiceSPA modelServiceSPA;
    private final ModelServiceSPMM modelServiceSPMM;
    private final ModelServiceVPA modelServiceVPA;

    private final JsonType<RegularInputs> regularSerializer;
    private final JsonType<ProceduralInputs> proceduralSerializer;
    private final JsonType<VPAInputs> vpaSerializer;

    public RunnerManager(ModelServiceDFA modelServiceDFA,
                         ModelServiceNFA modelServiceNFA,
                         ModelServiceMealy modelServiceMealy,
                         ModelServiceSBA modelServiceSBA,
                         ModelServiceSPA modelServiceSPA,
                         ModelServiceSPMM modelServiceSPMM,
                         ModelServiceVPA modelServiceVPA,
                         JsonType<RegularInputs> regularSerializer,
                         JsonType<ProceduralInputs> proceduralSerializer,
                         JsonType<VPAInputs> vpaSerializer) {
        this.modelServiceDFA = modelServiceDFA;
        this.modelServiceNFA = modelServiceNFA;
        this.modelServiceMealy = modelServiceMealy;
        this.modelServiceSBA = modelServiceSBA;
        this.modelServiceSPA = modelServiceSPA;
        this.modelServiceSPMM = modelServiceSPMM;
        this.modelServiceVPA = modelServiceVPA;
        this.regularSerializer = regularSerializer;
        this.proceduralSerializer = proceduralSerializer;
        this.vpaSerializer = vpaSerializer;
    }

    public void startLearningProcessSync(DBTesterExperiment experiment) {
        switch (experiment.getType()) {
            case DFA -> modelServiceDFA.startLearner(experiment);
            case NFA -> modelServiceNFA.startLearner(experiment);
            case MEALY -> modelServiceMealy.startLearner(experiment);
            case SBA -> modelServiceSBA.startLearner(experiment);
            case SPA -> modelServiceSPA.startLearner(experiment);
            case SPMM -> modelServiceSPMM.startLearner(experiment);
            case VPA -> modelServiceVPA.startLearner(experiment);
        }
    }

    public void submitRunnerAsync(DBRunnerExperiment experiment,
                                  EntityManagerFactory emf,
                                  Learner learner,
                                  Type type,
                                  EQOConfig eqoConfig) {
        final Runnable runnable = switch (type) {
            case DFA -> modelServiceDFA.createExperimentRunner(emf, experiment, eqoConfig, learner);
            case NFA -> modelServiceNFA.createExperimentRunner(emf, experiment, eqoConfig, learner);
            case MEALY -> modelServiceMealy.createExperimentRunner(emf, experiment, eqoConfig, learner);
            case SBA -> modelServiceSBA.createExperimentRunner(emf, experiment, eqoConfig, learner);
            case SPA -> modelServiceSPA.createExperimentRunner(emf, experiment, eqoConfig, learner);
            case SPMM -> modelServiceSPMM.createExperimentRunner(emf, experiment, eqoConfig, learner);
            case VPA -> modelServiceVPA.createExperimentRunner(emf, experiment, eqoConfig, learner);
        };

        EXECUTOR_SERVICE.submit(runnable);
    }

    public String inputsAsJson(Type type, String model, Format modelFormat) throws IOException {
        return switch (type) {
            case DFA -> {
                final RegularInputs dataDFA = modelServiceDFA.getInputs(model, modelFormat);
                yield regularSerializer.toJson(dataDFA);
            }
            case NFA -> {
                final RegularInputs dataNFA = modelServiceNFA.getInputs(model, modelFormat);
                yield regularSerializer.toJson(dataNFA);
            }
            case MEALY -> {
                final RegularInputs dataMealy = modelServiceMealy.getInputs(model, modelFormat);
                yield regularSerializer.toJson(dataMealy);
            }
            case SBA -> {
                final ProceduralInputs dataSBA = modelServiceSBA.getInputs(model, modelFormat);
                yield proceduralSerializer.toJson(dataSBA);
            }
            case SPA -> {
                final ProceduralInputs dataSPA = modelServiceSPA.getInputs(model, modelFormat);
                yield proceduralSerializer.toJson(dataSPA);
            }
            case SPMM -> {
                final ProceduralInputs dataSPMM = modelServiceSPMM.getInputs(model, modelFormat);
                yield proceduralSerializer.toJson(dataSPMM);
            }
            case VPA -> {
                final VPAInputs dataVPA = modelServiceVPA.getInputs(model, modelFormat);
                yield vpaSerializer.toJson(dataVPA);
            }
        };
    }
}
