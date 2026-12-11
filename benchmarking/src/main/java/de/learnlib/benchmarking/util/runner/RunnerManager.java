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
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import io.avaje.jsonb.JsonType;
import jakarta.inject.Singleton;
import jakarta.persistence.EntityManagerFactory;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.json.model.input.ProceduralInputs;
import net.automatalib.serialization.json.model.input.RegularInputs;
import net.automatalib.serialization.json.model.input.VPAInputs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
public class RunnerManager {

    final static Logger LOGGER = LoggerFactory.getLogger(RunnerManager.class);
    private static final ExecutorService EXECUTOR_SERVICE =
            Executors.newFixedThreadPool(Math.floorDiv(Runtime.getRuntime().availableProcessors(), 2) + 1);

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
        var runnable = switch (type) {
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

    public String inputsAsJson(Type type, String model) throws IOException, FormatException {
        return switch (type) {
            case DFA -> {
                var dataDFA = modelServiceDFA.getInputs(model);
                yield regularSerializer.toJson(dataDFA);
            }
            case NFA -> {
                var dataNFA = modelServiceNFA.getInputs(model);
                yield regularSerializer.toJson(dataNFA);
            }
            case MEALY -> {
                var dataMealy = modelServiceMealy.getInputs(model);
                yield regularSerializer.toJson(dataMealy);
            }
            case SBA -> {
                var dataSBA = modelServiceSBA.getInputs(model);
                yield proceduralSerializer.toJson(dataSBA);
            }
            case SPA -> {
                var dataSPA = modelServiceSPA.getInputs(model);
                yield proceduralSerializer.toJson(dataSPA);
            }
            case SPMM -> {
                var dataSPMM = modelServiceSPMM.getInputs(model);
                yield proceduralSerializer.toJson(dataSPMM);
            }
            case VPA -> {
                var dataVPA = modelServiceVPA.getInputs(model);
                yield vpaSerializer.toJson(dataVPA);
            }
        };
    }

}
