package de.learnlib.benchmarking.dto.experiment.input;

import de.learnlib.benchmarking.dto.EQOConfig;
import io.avaje.jsonb.Json;
import io.avaje.jsonb.Json.Import;

@Json
@Import(EQOConfig.class)
public record LearnerExperimentInput(String model, EQOConfig eqoConfig) {}
