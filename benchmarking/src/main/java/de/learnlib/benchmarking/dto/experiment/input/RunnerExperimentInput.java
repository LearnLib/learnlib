package de.learnlib.benchmarking.dto.experiment.input;

import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.factory.option.Learner;
import de.learnlib.factory.option.Type;
import io.avaje.jsonb.Json;
import io.avaje.jsonb.Json.Import;

@Json
@Import({Learner.class, EQOConfig.class})
public record RunnerExperimentInput(Type type, String model, Learner learner, EQOConfig eqoConfig) {}
