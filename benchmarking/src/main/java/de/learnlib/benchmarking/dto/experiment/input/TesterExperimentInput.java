package de.learnlib.benchmarking.dto.experiment.input;

import de.learnlib.factory.option.Learner;
import io.avaje.jsonb.Json;
import io.avaje.jsonb.Json.Import;

@Json
@Import(Learner.class)
public record TesterExperimentInput(String model, Learner learner) {}
